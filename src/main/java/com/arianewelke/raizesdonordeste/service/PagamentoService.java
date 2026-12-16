package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.*;
import com.arianewelke.raizesdonordeste.exception.ApiException;
import com.arianewelke.raizesdonordeste.integration.GatewayTimeoutException;
import com.arianewelke.raizesdonordeste.integration.PagamentoGateway;
import com.arianewelke.raizesdonordeste.integration.ResultadoGateway;
import com.arianewelke.raizesdonordeste.integration.SolicitacaoGateway;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoResponse;
import com.arianewelke.raizesdonordeste.repository.EstoqueRepository;
import com.arianewelke.raizesdonordeste.repository.PagamentoRepository;
import com.arianewelke.raizesdonordeste.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PedidoRepository pedidoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final EstoqueRepository estoqueRepository;
    private final PagamentoGateway pagamentoGateway;
    private final AuditoriaService auditoriaService;

    @Transactional(noRollbackFor = ApiException.class)
    public PagamentoResponse pagar(PagamentoRequest request, Long usuarioId) {
        Pedido pedido = pedidoRepository.findByIdParaAtualizar(request.pedidoId())
                .filter(p -> p.getUsuario().getUsuarioId().equals(usuarioId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "RECURSO_NAO_ENCONTRADO", "Pedido não encontrado."));

        Optional<Pagamento> existente = pagamentoRepository.findByChaveIdempotencia(request.chaveIdempotencia());
        if (existente.isPresent()) {
            Pagamento anterior = existente.get();
            if (!anterior.getPedido().getPedidoId().equals(pedido.getPedidoId())) {
                throw new ApiException(HttpStatus.CONFLICT, "CHAVE_IDEMPOTENCIA_EM_USO",
                        "Esta chave de idempotência já foi usada em outro pedido.");
            }
            return resultadoDe(anterior);
        }

        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            if (pedido.getStatus() == StatusPedido.CANCELADO) {
                throw new ApiException(HttpStatus.CONFLICT, "TRANSICAO_INVALIDA",
                        "Pedido cancelado não pode ser pago.");
            }
            throw new ApiException(HttpStatus.CONFLICT, "PAGAMENTO_JA_REALIZADO",
                    "Este pedido já foi pago.");
        }

        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        pagamento.setValor(pedido.getTotal());
        pagamento.setChaveIdempotencia(request.chaveIdempotencia());
        pagamento.setCriadoEm(LocalDateTime.now());

        try {
            ResultadoGateway resultado = pagamentoGateway.processar(new SolicitacaoGateway(
                    pedido.getPedidoId(), pedido.getTotal(), request.chaveIdempotencia(), request.simulacao()));
            pagamento.setRespostaGateway(resultado.mensagem());
            if (resultado.aprovado()) {
                pagamento.setStatus(StatusPagamento.APROVADO);
                confirmarPedido(pedido);
            } else {
                pagamento.setStatus(StatusPagamento.RECUSADO);
            }
        } catch (GatewayTimeoutException e) {
            pagamento.setStatus(StatusPagamento.TIMEOUT);
            pagamento.setRespostaGateway(e.getMessage());
        }

        pagamentoRepository.save(pagamento);
        auditoriaService.registrar(usuarioId, "PAGAMENTO_" + pagamento.getStatus(), "PAGAMENTO",
                pagamento.getPagamentoId(), null,
                "pedidoId=" + pedido.getPedidoId() + ", valor=" + pagamento.getValor());
        return resultadoDe(pagamento);
    }

    private void confirmarPedido(Pedido pedido) {
        Set<Long> produtoIds = pedido.getItens().stream()
                .map(i -> i.getProduto().getProdutoId())
                .collect(Collectors.toSet());

        Map<Long, Estoque> estoques = estoqueRepository
                .findParaReserva(pedido.getUnidade().getUnidadeId(), produtoIds).stream()
                .collect(Collectors.toMap(e -> e.getProduto().getProdutoId(), e -> e));

        for (ItemPedido item : pedido.getItens()) {
            Estoque estoque = estoques.get(item.getProduto().getProdutoId());
            estoque.setSaldoFisico(estoque.getSaldoFisico() - item.getQuantidade());
            estoque.setReservado(estoque.getReservado() - item.getQuantidade());
        }
        pedido.setStatus(StatusPedido.CONFIRMADO);
    }

    private PagamentoResponse resultadoDe(Pagamento pagamento) {
        return switch (pagamento.getStatus()) {
            case APROVADO -> PagamentoResponse.de(pagamento);
            case RECUSADO -> throw new ApiException(HttpStatus.valueOf(422),
                    "PAGAMENTO_RECUSADO", pagamento.getRespostaGateway());
            case TIMEOUT -> throw new ApiException(HttpStatus.GATEWAY_TIMEOUT, "GATEWAY_TIMEOUT",
                    "O gateway não respondeu no tempo limite. Tente novamente com uma nova chave de idempotência.");
        };
    }
}
