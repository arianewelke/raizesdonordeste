
package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.*;
import com.arianewelke.raizesdonordeste.integration.GatewayTimeoutException;
import com.arianewelke.raizesdonordeste.integration.PagamentoGateway;
import com.arianewelke.raizesdonordeste.integration.ResultadoGateway;
import com.arianewelke.raizesdonordeste.model.dto.*;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoResponse;
import com.arianewelke.raizesdonordeste.repository.PedidoRepository;
import com.arianewelke.raizesdonordeste.repository.PagamentoRepository;
import com.arianewelke.raizesdonordeste.repository.EstoqueRepository;
import com.arianewelke.raizesdonordeste.exception.ApiException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock private PedidoRepository pedidoRepository;
    @Mock private PagamentoRepository pagamentoRepository;
    @Mock private EstoqueRepository estoqueRepository;
    @Mock private PagamentoGateway pagamentoGateway;
    @Mock private AuditoriaService auditoriaService;

    @InjectMocks
    private PagamentoService pagamentoService;

    @Test
    void deveAprovarPagamentoEConfirmarPedido() {
        Pedido pedido = criarPedido();
        Estoque estoque = criarEstoque();

        PagamentoRequest request = new PagamentoRequest(
                1L, "chave-1", SimulacaoPagamento.APROVAR
        );

        when(pedidoRepository.findByIdParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findByChaveIdempotencia("chave-1"))
                .thenReturn(Optional.empty());
        when(pagamentoGateway.processar(any()))
                .thenReturn(new ResultadoGateway(true, "TRANSACAO-123","Pagamento aprovado"));
        when(estoqueRepository.findParaReserva(eq(1L), anySet()))
                .thenReturn(List.of(estoque));
        when(pagamentoRepository.save(any(Pagamento.class)))
                .thenAnswer(invocation -> {
                    Pagamento p = invocation.getArgument(0);
                    p.setPagamentoId(10L);
                    return p;
                });

        PagamentoResponse response = pagamentoService.pagar(request, 5L);

        assertEquals(StatusPagamento.APROVADO, response.status());
        assertEquals(StatusPedido.CONFIRMADO, response.statusPedido());
        assertEquals(new BigDecimal("25.00"), response.valor());

        assertEquals(15, estoque.getSaldoFisico());
        assertEquals(0, estoque.getReservado());
        assertEquals(StatusPedido.CONFIRMADO, pedido.getStatus());

        verify(pagamentoRepository).save(any(Pagamento.class));
        verify(auditoriaService).registrar(
                eq(5L), eq("PAGAMENTO_APROVADO"), eq("PAGAMENTO"),
                any(), isNull(), anyString()
        );
    }

    @Test
    void naoDevePagarPedidoDeOutroUsuario() {
        Pedido pedido = criarPedido();
        pedido.getUsuario().setUsuarioId(99L);

        when(pedidoRepository.findByIdParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));

        PagamentoRequest request = new PagamentoRequest(
                1L, "chave-1", SimulacaoPagamento.APROVAR
        );

        assertThrows(ApiException.class,
                () -> pagamentoService.pagar(request, 5L));

        verifyNoInteractions(pagamentoGateway);
        verify(pagamentoRepository, never()).save(any());
    }

    @Test
    void naoDevePagarPedidoJaConfirmado() {
        Pedido pedido = criarPedido();
        pedido.setStatus(StatusPedido.CONFIRMADO);

        when(pedidoRepository.findByIdParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));

        PagamentoRequest request = new PagamentoRequest(
                1L, "chave-1", SimulacaoPagamento.APROVAR
        );

        assertThrows(ApiException.class,
                () -> pagamentoService.pagar(request, 5L));

        verifyNoInteractions(pagamentoGateway);
    }

    @Test
    void naoDeveReutilizarChaveEmOutroPedido() {
        Pedido pedido = criarPedido();

        Pagamento anterior = new Pagamento();
        Pedido outroPedido = new Pedido();
        outroPedido.setPedidoId(2L);
        anterior.setPedido(outroPedido);

        when(pedidoRepository.findByIdParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findByChaveIdempotencia("chave-1"))
                .thenReturn(Optional.of(anterior));

        PagamentoRequest request = new PagamentoRequest(
                1L, "chave-1", SimulacaoPagamento.APROVAR
        );

        assertThrows(ApiException.class,
                () -> pagamentoService.pagar(request, 5L));

        verify(pagamentoRepository, never()).save(any());
        verifyNoInteractions(pagamentoGateway);
    }

    @Test
    void deveRetornarPagamentoExistenteParaMesmaChave() {
        Pedido pedido = criarPedido();

        Pagamento anterior = new Pagamento();
        anterior.setPagamentoId(10L);
        anterior.setPedido(pedido);
        anterior.setStatus(StatusPagamento.APROVADO);
        anterior.setValor(new BigDecimal("25.00"));
        anterior.setRespostaGateway("Pagamento aprovado");

        when(pedidoRepository.findByIdParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findByChaveIdempotencia("chave-1"))
                .thenReturn(Optional.of(anterior));

        PagamentoRequest request = new PagamentoRequest(
                1L, "chave-1", SimulacaoPagamento.APROVAR
        );

        PagamentoResponse response = pagamentoService.pagar(request, 5L);

        assertEquals(10L, response.pagamentoId());
        assertEquals(StatusPagamento.APROVADO, response.status());

        verifyNoInteractions(pagamentoGateway);
        verify(pagamentoRepository, never()).save(any());
    }

    private Pedido criarPedido() {
        Usuario usuario = new Usuario();
        usuario.setUsuarioId(5L);

        Unidade unidade = new Unidade();
        unidade.setUnidadeId(1L);

        Produto produto = new Produto();
        produto.setProdutoId(10L);
        produto.setNome("Tapioca");

        ItemPedido item = new ItemPedido();
        item.setProduto(produto);
        item.setQuantidade(5);

        Pedido pedido = new Pedido();
        pedido.setPedidoId(1L);
        pedido.setUsuario(usuario);
        pedido.setUnidade(unidade);
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setTotal(new BigDecimal("25.00"));
        pedido.setItens(List.of(item));

        return pedido;
    }

    private Estoque criarEstoque() {
        Produto produto = new Produto();
        produto.setProdutoId(10L);

        Estoque estoque = new Estoque();
        estoque.setProduto(produto);
        estoque.setSaldoFisico(20);
        estoque.setReservado(5);

        return estoque;
    }

    @Test
    void deveRegistrarPagamentoRecusado() {
        Pedido pedido = criarPedido();

        when(pedidoRepository.findByIdParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findByChaveIdempotencia("chave-2"))
                .thenReturn(Optional.empty());
        when(pagamentoGateway.processar(any()))
                .thenReturn(new ResultadoGateway(
                        false, "TRANSACAO-456", "Pagamento recusado"
                ));

        PagamentoRequest request = new PagamentoRequest(
                1L, "chave-2", SimulacaoPagamento.RECUSAR
        );

        assertThrows(ApiException.class,
                () -> pagamentoService.pagar(request, 5L));

        verify(pagamentoRepository).save(argThat(p ->
                p.getStatus() == StatusPagamento.RECUSADO
        ));
    }

    @Test
    void deveRegistrarPagamentoComTimeout() {
        Pedido pedido = criarPedido();

        when(pedidoRepository.findByIdParaAtualizar(1L))
                .thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findByChaveIdempotencia("chave-3"))
                .thenReturn(Optional.empty());
        when(pagamentoGateway.processar(any()))
                .thenThrow(new GatewayTimeoutException("Tempo limite excedido"));

        PagamentoRequest request = new PagamentoRequest(
                1L, "chave-3", SimulacaoPagamento.TIMEOUT
        );

        assertThrows(ApiException.class,
                () -> pagamentoService.pagar(request, 5L));

        verify(pagamentoRepository).save(argThat(p ->
                p.getStatus() == StatusPagamento.TIMEOUT
        ));
    }
}
