package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.Estoque;
import com.arianewelke.raizesdonordeste.entity.Produto;
import com.arianewelke.raizesdonordeste.entity.TipoMovimentacao;
import com.arianewelke.raizesdonordeste.model.dto.*;
import com.arianewelke.raizesdonordeste.model.dto.AjusteEstoqueRequest;
import com.arianewelke.raizesdonordeste.model.dto.EstoqueResponse;
import com.arianewelke.raizesdonordeste.repository.EstoqueRepository;
import com.arianewelke.raizesdonordeste.exception.ApiException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @Mock
    private EstoqueRepository estoqueRepository;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private EstoqueService estoqueService;

    @Test
    void deveAdicionarEstoqueComEntrada() {
        Estoque estoque = criarEstoque(20, 5);

        AjusteEstoqueRequest request =
                new AjusteEstoqueRequest(TipoMovimentacao.ENTRADA, 10, "Reposição");

        when(estoqueRepository.findParaReserva(1L, List.of(10L)))
                .thenReturn(List.of(estoque));

        EstoqueResponse response = estoqueService.ajustar(1L, 10L, request, 5L);

        assertEquals(30, response.saldoFisico());
        assertEquals(5, response.reservado());
        assertEquals(25, response.disponivel());

        verify(auditoriaService).registrar(
                eq(5L), eq("AJUSTE_ESTOQUE"), eq("ESTOQUE"),
                any(), anyString(), anyString()
        );
    }

    @Test
    void deveRetirarEstoqueSemComprometerReserva() {
        Estoque estoque = criarEstoque(20, 5);

        AjusteEstoqueRequest request =
                new AjusteEstoqueRequest(TipoMovimentacao.SAIDA, 10, "Ajuste");

        when(estoqueRepository.findParaReserva(1L, List.of(10L)))
                .thenReturn(List.of(estoque));

        EstoqueResponse response = estoqueService.ajustar(1L, 10L, request, 5L);

        assertEquals(10, response.saldoFisico());
        assertEquals(5, response.reservado());
        assertEquals(5, response.disponivel());
    }

    @Test
    void naoDeveRetirarEstoqueAbaixoDaQuantidadeReservada() {
        Estoque estoque = criarEstoque(10, 7);

        AjusteEstoqueRequest request =
                new AjusteEstoqueRequest(TipoMovimentacao.SAIDA, 5, "Ajuste");

        when(estoqueRepository.findParaReserva(1L, List.of(10L)))
                .thenReturn(List.of(estoque));

        assertThrows(ApiException.class,
                () -> estoqueService.ajustar(1L, 10L, request, 5L));

        assertEquals(10, estoque.getSaldoFisico());
        verify(auditoriaService, never()).registrar(
                any(), anyString(), anyString(), any(), any(), any()
        );
    }

    @Test
    void deveLancarErroQuandoEstoqueNaoExistir() {
        AjusteEstoqueRequest request =
                new AjusteEstoqueRequest(TipoMovimentacao.ENTRADA, 5, "Reposição");

        when(estoqueRepository.findParaReserva(1L, List.of(10L)))
                .thenReturn(List.of());

        assertThrows(ApiException.class,
                () -> estoqueService.ajustar(1L, 10L, request, 5L));

        verify(auditoriaService, never()).registrar(
                any(), anyString(), anyString(), any(), any(), any()
        );
    }

    private Estoque criarEstoque(int saldo, int reservado) {
        Produto produto = new Produto();
        produto.setProdutoId(10L);
        produto.setNome("Tapioca");

        Estoque estoque = new Estoque();
        estoque.setEstoqueId(100L);
        estoque.setProduto(produto);
        estoque.setSaldoFisico(saldo);
        estoque.setReservado(reservado);
        estoque.setOfertadoNaUnidade(true);

        return estoque;
    }
}
