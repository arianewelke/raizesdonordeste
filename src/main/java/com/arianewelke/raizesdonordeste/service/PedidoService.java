package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.*;
import com.arianewelke.raizesdonordeste.exception.ApiException;
import com.arianewelke.raizesdonordeste.exception.DetalheErro;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.model.dto.PedidoCriacaoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PedidoResponse;
import com.arianewelke.raizesdonordeste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final long MINUTOS_RESERVA = 15;

    private final PedidoRepository pedidoRepository;
    private final UnidadeRepository unidadeRepository;
    private final ProdutoRepository produtoRepository;
    private final EstoqueRepository estoqueRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    @Transactional
    public PedidoResponse criar(PedidoCriacaoRequest request, Long usuarioId) {
        Unidade unidade = unidadeRepository.findById(request.unidadeId())
                .filter(Unidade::isAtiva)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "RECURSO_NAO_ENCONTRADO", "Unidade não encontrada."));

        // junta itens repetidos do mesmo produto
        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        for (var item : request.itens()) {
            quantidades.merge(item.produtoId(), item.quantidade(), Integer::sum);
        }

        Map<Long, Produto> produtos = produtoRepository.findAllById(quantidades.keySet()).stream()
                .collect(Collectors.toMap(Produto::getProdutoId, p -> p));
        if (produtos.size() != quantidades.size()) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "RECURSO_NAO_ENCONTRADO", "Um ou mais produtos não foram encontrados.");
        }

        // bloqueio pessimista: trava as linhas de estoque até o fim da transação
        Map<Long, Estoque> estoques = estoqueRepository
                .findParaReserva(unidade.getUnidadeId(), quantidades.keySet()).stream()
                .collect(Collectors.toMap(e -> e.getProduto().getProdutoId(), e -> e));

        List<DetalheErro> faltas = new ArrayList<>();
        for (var entrada : quantidades.entrySet()) {
            Produto produto = produtos.get(entrada.getKey());
            Estoque estoque = estoques.get(entrada.getKey());

            if (!produto.isAtivo() || estoque == null || !estoque.isOfertadoNaUnidade()) {
                throw new ApiException(HttpStatus.CONFLICT, "PRODUTO_INDISPONIVEL",
                        "O produto '" + produto.getNome() + "' não está disponível nesta unidade.");
            }
            int disponivel = estoque.getSaldoFisico() - estoque.getReservado();
            if (disponivel < entrada.getValue()) {
                faltas.add(new DetalheErro("itens", produto.getNome() + ": disponível " + Math.max(disponivel, 0)));
            }
        }
        if (!faltas.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "ESTOQUE_INSUFICIENTE",
                    "Não há quantidade suficiente para um ou mais itens.", faltas);
        }

        LocalDateTime agora = LocalDateTime.now();
        Pedido pedido = new Pedido();
        pedido.setUnidade(unidade);
        pedido.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        pedido.setCanalPedido(request.canalPedido());
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setCriadoEm(agora);
        pedido.setExpiraEm(agora.plusMinutes(MINUTOS_RESERVA));

        BigDecimal total = BigDecimal.ZERO;
        for (var entrada : quantidades.entrySet()) {
            Produto produto = produtos.get(entrada.getKey());
            Estoque estoque = estoques.get(entrada.getKey());
            estoque.setReservado(estoque.getReservado() + entrada.getValue());

            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(entrada.getValue());
            item.setPrecoUnitario(produto.getPrecoBase());
            pedido.getItens().add(item);

            total = total.add(produto.getPrecoBase().multiply(BigDecimal.valueOf(entrada.getValue())));
        }
        pedido.setTotal(total);

        Pedido salvo = pedidoRepository.save(pedido);
        auditoriaService.registrar(usuarioId, "CRIAR_PEDIDO", "PEDIDO", salvo.getPedidoId(), null,
                "status=" + salvo.getStatus() + ", canal=" + salvo.getCanalPedido() + ", total=" + salvo.getTotal());
        return PedidoResponse.de(salvo);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<PedidoResponse> listar(CanalPedido canal, StatusPedido status, Long unidadeId,
                                                 int page, int limit, Long usuarioId, UsuarioPerfil perfil) {
        Long filtroUsuario = perfil == UsuarioPerfil.CLIENTE ? usuarioId : null;
        Page<Pedido> pagina = pedidoRepository.buscar(filtroUsuario, canal, status, unidadeId,
                PageRequest.of(page - 1, limit));
        return PaginaResponse.de(pagina.map(PedidoResponse::de));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id, Long usuarioId, UsuarioPerfil perfil) {
        return pedidoRepository.findById(id)
                .filter(p -> podeAcessar(p, usuarioId, perfil))
                .map(PedidoResponse::de)
                .orElseThrow(this::pedidoNaoEncontrado);
    }

    @Transactional
    public PedidoResponse avancarStatus(Long id, StatusPedido destino, Long usuarioId, UsuarioPerfil perfil) {
        Pedido pedido = pedidoRepository.findByIdParaAtualizar(id)
                .orElseThrow(this::pedidoNaoEncontrado);

        StatusPedido esperado = pedido.getStatus().proximo();
        if (esperado == null || destino != esperado) {
            throw new ApiException(HttpStatus.CONFLICT, "TRANSICAO_INVALIDA",
                    "Transição inválida: de " + pedido.getStatus() + " para " + destino + ".");
        }
        if (!perfilPodeAvancarPara(perfil, destino)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                    "Seu perfil não pode registrar a passagem para " + destino + ".");
        }
        StatusPedido anterior = pedido.getStatus();
        pedido.setStatus(destino);
        auditoriaService.registrar(
                usuarioId,
                "ALTERAR_STATUS",
                "PEDIDO",
                pedido.getPedidoId(),
                "status=" + anterior,
                "status=" + destino
        );
        return PedidoResponse.de(pedido);
    }

    @Transactional
    public PedidoResponse cancelar(Long id, Long usuarioId, UsuarioPerfil perfil) {
        Pedido pedido = pedidoRepository.findByIdParaAtualizar(id)
                .filter(p -> podeAcessar(p, usuarioId, perfil))
                .orElseThrow(this::pedidoNaoEncontrado);

        if (!pedido.getStatus().podeCancelar()) {
            throw new ApiException(HttpStatus.CONFLICT, "TRANSICAO_INVALIDA",
                    "Pedido " + pedido.getStatus() + " não pode ser cancelado.");
        }

        boolean jaPago = pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO;
        Set<Long> produtoIds = pedido.getItens().stream()
                .map(i -> i.getProduto().getProdutoId())
                .collect(Collectors.toSet());
        Map<Long, Estoque> estoques = estoqueRepository
                .findParaReserva(pedido.getUnidade().getUnidadeId(), produtoIds).stream()
                .collect(Collectors.toMap(e -> e.getProduto().getProdutoId(), e -> e));
        StatusPedido anterior = pedido.getStatus();

        for (ItemPedido item : pedido.getItens()) {
            Estoque estoque = estoques.get(item.getProduto().getProdutoId());
            if (jaPago) {
                estoque.setSaldoFisico(estoque.getSaldoFisico() + item.getQuantidade()); // devolve o item
            } else {
                estoque.setReservado(estoque.getReservado() - item.getQuantidade());     // libera a reserva
            }
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        auditoriaService.registrar(usuarioId, "CANCELAR_PEDIDO", "PEDIDO", pedido.getPedidoId(),
                "status=" + anterior, jaPago ? "status=CANCELADO, estorno simulado" : "status=CANCELADO");
        return PedidoResponse.de(pedido);
    }

    private boolean podeAcessar(Pedido pedido, Long usuarioId, UsuarioPerfil perfil) {
        return perfil != UsuarioPerfil.CLIENTE || pedido.getUsuario().getUsuarioId().equals(usuarioId);
    }

    private boolean perfilPodeAvancarPara(UsuarioPerfil perfil, StatusPedido destino) {
        return switch (destino) {
            case EM_PREPARO, PRONTO -> perfil == UsuarioPerfil.COZINHA || perfil == UsuarioPerfil.GERENTE;
            case RETIRADO -> perfil == UsuarioPerfil.ATENDENTE || perfil == UsuarioPerfil.GERENTE;
            default -> false;
        };
    }

    private ApiException pedidoNaoEncontrado() {
        return new ApiException(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO", "Pedido não encontrado.");
    }
}
