package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.*;
import com.arianewelke.raizesdonordeste.exception.ApiException;
import com.arianewelke.raizesdonordeste.exception.DetalheErro;
import com.arianewelke.raizesdonordeste.model.dto.PedidoCriacaoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PedidoResponse;
import com.arianewelke.raizesdonordeste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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

        return PedidoResponse.de(pedidoRepository.save(pedido));
    }
}
