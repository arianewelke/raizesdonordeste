package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.*;
import com.arianewelke.raizesdonordeste.model.dto.PedidoCriacaoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PedidoResponse;
import com.arianewelke.raizesdonordeste.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
}