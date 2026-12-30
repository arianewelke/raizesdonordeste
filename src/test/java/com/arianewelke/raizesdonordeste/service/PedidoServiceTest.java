package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.*;
import com.arianewelke.raizesdonordeste.exception.ApiException;
import com.arianewelke.raizesdonordeste.model.dto.PedidoCriacaoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PedidoResponse;
import com.arianewelke.raizesdonordeste.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private UnidadeRepository unidadeRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private EstoqueRepository estoqueRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void deveCriarPedidoComEstoqueDisponivel() {
        // Arrange: preparação dos objetos
        Long usuarioId = 5L;

        Unidade unidade = new Unidade();
        unidade.setUnidadeId(1L);
        unidade.setAtiva(true);

        Produto produto = new Produto();
        produto.setProdutoId(10L);
        produto.setNome("Tapioca");
        produto.setPrecoBase(new BigDecimal("15.00"));
        produto.setAtivo(true);

        Estoque estoque = new Estoque();
        estoque.setProduto(produto);
        estoque.setSaldoFisico(20);
        estoque.setReservado(3);
        estoque.setOfertadoNaUnidade(true);

        Usuario usuario = new Usuario();

        PedidoCriacaoRequest request = new PedidoCriacaoRequest(
                1L,
                CanalPedido.APP,
                List.of(new PedidoCriacaoRequest.ItemRequest(10L, 2))
        );

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(produtoRepository.findAllById(any()))
                .thenReturn(List.of(produto));

        when(estoqueRepository.findParaReserva(eq(1L), any()))
                .thenReturn(List.of(estoque));

        when(usuarioRepository.getReferenceById(usuarioId))
                .thenReturn(usuario);

        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> {
                    Pedido pedido = invocation.getArgument(0);
                    pedido.setPedidoId(100L);
                    return pedido;
                });

        // Act: execução do método
        PedidoResponse response = pedidoService.criar(request, usuarioId);

        // Assert: validação dos resultados
        assertNotNull(response);
        assertEquals(100L, response.pedidoId());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, response.status());
        assertEquals(new BigDecimal("30.00"), response.total());

        assertEquals(1, response.itens().size());
        assertEquals(2, response.itens().get(0).quantidade());

        assertEquals(5, estoque.getReservado());
        assertEquals(20, estoque.getSaldoFisico());

        verify(pedidoRepository).save(any(Pedido.class));
        verify(auditoriaService).registrar(
                eq(usuarioId),
                eq("CRIAR_PEDIDO"),
                eq("PEDIDO"),
                eq(100L),
                isNull(),
                anyString()
        );
    }

    // ---------- Criação: cenários de erro ----------

    @Test
    void naoDeveCriarPedidoParaUnidadeInexistente() {
        when(unidadeRepository.findById(99L)).thenReturn(Optional.empty());

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.criar(requisicao(99L, 10L, 1), 5L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatus());
        assertEquals("RECURSO_NAO_ENCONTRADO", erro.getCodigo());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarPedidoComProdutoInexistente() {
        when(unidadeRepository.findById(1L)).thenReturn(Optional.of(unidade(1L)));
        when(produtoRepository.findAllById(any())).thenReturn(List.of());

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.criar(requisicao(1L, 999L, 1), 5L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatus());
        assertEquals("RECURSO_NAO_ENCONTRADO", erro.getCodigo());
        verify(estoqueRepository, never()).findParaReserva(any(), any());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarPedidoComEstoqueInsuficiente() {
        Produto produto = produto(10L, "15.00");
        Estoque estoque = estoque(produto, 1, 0);   // só 1 disponível

        when(unidadeRepository.findById(1L)).thenReturn(Optional.of(unidade(1L)));
        when(produtoRepository.findAllById(any())).thenReturn(List.of(produto));
        when(estoqueRepository.findParaReserva(eq(1L), any())).thenReturn(List.of(estoque));

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.criar(requisicao(1L, 10L, 2), 5L));

        assertEquals(HttpStatus.CONFLICT, erro.getStatus());
        assertEquals("ESTOQUE_INSUFICIENTE", erro.getCodigo());
        assertEquals(1, erro.getDetalhes().size());
        assertEquals(0, estoque.getReservado());   // nada foi reservado
        verify(pedidoRepository, never()).save(any());
        verifyNoInteractions(auditoriaService);
    }

    @Test
    void naoDeveCriarPedidoComProdutoNaoOfertadoNaUnidade() {
        Produto produto = produto(10L, "15.00");
        Estoque estoque = estoque(produto, 10, 0);
        estoque.setOfertadoNaUnidade(false);

        when(unidadeRepository.findById(1L)).thenReturn(Optional.of(unidade(1L)));
        when(produtoRepository.findAllById(any())).thenReturn(List.of(produto));
        when(estoqueRepository.findParaReserva(eq(1L), any())).thenReturn(List.of(estoque));

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.criar(requisicao(1L, 10L, 1), 5L));

        assertEquals(HttpStatus.CONFLICT, erro.getStatus());
        assertEquals("PRODUTO_INDISPONIVEL", erro.getCodigo());
        verify(pedidoRepository, never()).save(any());
    }

    // ---------- Atualização de status ----------

    @Test
    void deveAvancarDeConfirmadoParaEmPreparoComoCozinha() {
        Pedido pedido = pedido(StatusPedido.CONFIRMADO, 5L, estoque(produto(10L, "15.00"), 20, 0), 2);
        when(pedidoRepository.findByIdParaAtualizar(1L)).thenReturn(Optional.of(pedido));

        PedidoResponse response = pedidoService.avancarStatus(1L, StatusPedido.EM_PREPARO, 3L, UsuarioPerfil.COZINHA);

        assertEquals(StatusPedido.EM_PREPARO, response.status());
        verify(auditoriaService).registrar(3L, "ALTERAR_STATUS", "PEDIDO", 1L,
                "status=CONFIRMADO", "status=EM_PREPARO");
    }

    @Test
    void naoDevePularEtapaDoStatus() {
        Pedido pedido = pedido(StatusPedido.CONFIRMADO, 5L, estoque(produto(10L, "15.00"), 20, 0), 2);
        when(pedidoRepository.findByIdParaAtualizar(1L)).thenReturn(Optional.of(pedido));

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.avancarStatus(1L, StatusPedido.PRONTO, 3L, UsuarioPerfil.GERENTE));

        assertEquals(HttpStatus.CONFLICT, erro.getStatus());
        assertEquals("TRANSICAO_INVALIDA", erro.getCodigo());
        assertEquals(StatusPedido.CONFIRMADO, pedido.getStatus());
        verifyNoInteractions(auditoriaService);
    }

    @Test
    void cozinhaNaoDeveRegistrarRetirada() {
        Pedido pedido = pedido(StatusPedido.PRONTO, 5L, estoque(produto(10L, "15.00"), 20, 0), 2);
        when(pedidoRepository.findByIdParaAtualizar(1L)).thenReturn(Optional.of(pedido));

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.avancarStatus(1L, StatusPedido.RETIRADO, 3L, UsuarioPerfil.COZINHA));

        assertEquals(HttpStatus.FORBIDDEN, erro.getStatus());
        assertEquals(StatusPedido.PRONTO, pedido.getStatus());
    }

    // ---------- Cancelamento ----------

    @Test
    void deveCancelarPedidoAguardandoPagamentoLiberandoReserva() {
        Estoque estoque = estoque(produto(10L, "15.00"), 20, 2);
        Pedido pedido = pedido(StatusPedido.AGUARDANDO_PAGAMENTO, 5L, estoque, 2);
        when(pedidoRepository.findByIdParaAtualizar(1L)).thenReturn(Optional.of(pedido));
        when(estoqueRepository.findParaReserva(eq(1L), any())).thenReturn(List.of(estoque));

        PedidoResponse response = pedidoService.cancelar(1L, 5L, UsuarioPerfil.CLIENTE);

        assertEquals(StatusPedido.CANCELADO, response.status());
        assertEquals(0, estoque.getReservado());    // reserva liberada
        assertEquals(20, estoque.getSaldoFisico()); // saldo físico não muda
        verify(auditoriaService).registrar(5L, "CANCELAR_PEDIDO", "PEDIDO", 1L,
                "status=AGUARDANDO_PAGAMENTO", "status=CANCELADO");
    }

    @Test
    void deveCancelarPedidoConfirmadoDevolvendoSaldo() {
        Estoque estoque = estoque(produto(10L, "15.00"), 18, 0); // pagamento já baixou 2 unidades
        Pedido pedido = pedido(StatusPedido.CONFIRMADO, 5L, estoque, 2);
        when(pedidoRepository.findByIdParaAtualizar(1L)).thenReturn(Optional.of(pedido));
        when(estoqueRepository.findParaReserva(eq(1L), any())).thenReturn(List.of(estoque));

        PedidoResponse response = pedidoService.cancelar(1L, 5L, UsuarioPerfil.CLIENTE);

        assertEquals(StatusPedido.CANCELADO, response.status());
        assertEquals(20, estoque.getSaldoFisico()); // itens devolvidos ao estoque
        verify(auditoriaService).registrar(5L, "CANCELAR_PEDIDO", "PEDIDO", 1L,
                "status=CONFIRMADO", "status=CANCELADO, estorno simulado");
    }

    @Test
    void naoDeveCancelarPedidoEmPreparo() {
        Pedido pedido = pedido(StatusPedido.EM_PREPARO, 5L, estoque(produto(10L, "15.00"), 18, 0), 2);
        when(pedidoRepository.findByIdParaAtualizar(1L)).thenReturn(Optional.of(pedido));

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.cancelar(1L, 5L, UsuarioPerfil.CLIENTE));

        assertEquals(HttpStatus.CONFLICT, erro.getStatus());
        assertEquals("TRANSICAO_INVALIDA", erro.getCodigo());
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
        verify(estoqueRepository, never()).findParaReserva(any(), any());
    }

    @Test
    void clienteNaoDeveCancelarPedidoDeOutroCliente() {
        Pedido pedido = pedido(StatusPedido.AGUARDANDO_PAGAMENTO, 5L, estoque(produto(10L, "15.00"), 20, 2), 2);
        when(pedidoRepository.findByIdParaAtualizar(1L)).thenReturn(Optional.of(pedido));

        ApiException erro = assertThrows(ApiException.class,
                () -> pedidoService.cancelar(1L, 77L, UsuarioPerfil.CLIENTE));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatus());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, pedido.getStatus());
    }

    // ---------- Métodos auxiliares ----------

    private PedidoCriacaoRequest requisicao(Long unidadeId, Long produtoId, int quantidade) {
        return new PedidoCriacaoRequest(unidadeId, CanalPedido.APP,
                List.of(new PedidoCriacaoRequest.ItemRequest(produtoId, quantidade)));
    }

    private Unidade unidade(Long id) {
        Unidade unidade = new Unidade();
        unidade.setUnidadeId(id);
        unidade.setAtiva(true);
        return unidade;
    }

    private Produto produto(Long id, String preco) {
        Produto produto = new Produto();
        produto.setProdutoId(id);
        produto.setNome("Tapioca");
        produto.setPrecoBase(new BigDecimal(preco));
        produto.setAtivo(true);
        return produto;
    }

    private Estoque estoque(Produto produto, int saldoFisico, int reservado) {
        Estoque estoque = new Estoque();
        estoque.setProduto(produto);
        estoque.setSaldoFisico(saldoFisico);
        estoque.setReservado(reservado);
        estoque.setOfertadoNaUnidade(true);
        return estoque;
    }

    private Pedido pedido(StatusPedido status, Long donoId, Estoque estoque, int quantidade) {
        Usuario dono = new Usuario();
        dono.setUsuarioId(donoId);

        Pedido pedido = new Pedido();
        pedido.setPedidoId(1L);
        pedido.setUnidade(unidade(1L));
        pedido.setUsuario(dono);
        pedido.setCanalPedido(CanalPedido.APP);
        pedido.setStatus(status);
        pedido.setTotal(estoque.getProduto().getPrecoBase().multiply(BigDecimal.valueOf(quantidade)));

        ItemPedido item = new ItemPedido();
        item.setPedido(pedido);
        item.setProduto(estoque.getProduto());
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(estoque.getProduto().getPrecoBase());
        pedido.getItens().add(item);
        return pedido;
    }
}
