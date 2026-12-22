
package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.Unidade;
import com.arianewelke.raizesdonordeste.model.dto.CardapioItemResponse;
import com.arianewelke.raizesdonordeste.model.dto.EstoqueResponse;
import com.arianewelke.raizesdonordeste.model.dto.UnidadeResponse;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.repository.UnidadeRepository;
import com.arianewelke.raizesdonordeste.repository.EstoqueRepository;
import com.arianewelke.raizesdonordeste.exception.ApiException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnidadeServiceTest {

    @Mock
    private UnidadeRepository unidadeRepository;

    @Mock
    private EstoqueRepository estoqueRepository;

    @InjectMocks
    private UnidadeService unidadeService;

    @Test
    void deveListarUnidadesAtivas() {
        Unidade unidade = new Unidade();
        unidade.setUnidadeId(1L);
        unidade.setNome("Raízes Boa Viagem");
        unidade.setCidade("Recife");
        unidade.setAtiva(true);

        Page<Unidade> pagina = new PageImpl<>(
                List.of(unidade),
                PageRequest.of(0, 10, Sort.by("nome")),
                1
        );

        when(unidadeRepository.findByAtivaTrue(any(Pageable.class)))
                .thenReturn(pagina);

        PaginaResponse<UnidadeResponse> response =
                unidadeService.listar(1, 10);

        assertEquals(1, response.itens().size());
        assertEquals(1, response.page());
        assertEquals(10, response.limit());
        assertEquals(1, response.total());

        assertEquals("Raízes Boa Viagem", response.itens().get(0).nome());
        assertEquals("Recife", response.itens().get(0).cidade());

        verify(unidadeRepository).findByAtivaTrue(argThat(pageable ->
                pageable.getSort().getOrderFor("nome") != null
        ));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverUnidades() {
        when(unidadeRepository.findByAtivaTrue(any(Pageable.class)))
                .thenReturn(Page.empty(PageRequest.of(0, 10)));

        PaginaResponse<UnidadeResponse> response =
                unidadeService.listar(1, 10);

        assertTrue(response.itens().isEmpty());
        assertEquals(0, response.total());
    }

    @Test
    void naoDeveListarCardapioDeUnidadeInexistente() {
        when(unidadeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ApiException.class,
                () -> unidadeService.cardapio(99L, 1, 10));

        verifyNoInteractions(estoqueRepository);
    }

    @Test
    void naoDeveConsultarEstoqueDeUnidadeInativa() {
        Unidade unidade = new Unidade();
        unidade.setUnidadeId(99L);
        unidade.setAtiva(false);

        when(unidadeRepository.findById(99L))
                .thenReturn(Optional.of(unidade));

        assertThrows(ApiException.class,
                () -> unidadeService.estoque(99L));

        verifyNoInteractions(estoqueRepository);
    }


    @Test
    void deveRetornarCardapioDaUnidadeAtiva() {
        Unidade unidade = new Unidade();
        unidade.setUnidadeId(1L);
        unidade.setAtiva(true);

        CardapioItemResponse item = new CardapioItemResponse(
                10L,
                "Tapioca de queijo coalho",
                "Tapioca recheada com queijo coalho",
                new BigDecimal("12.50"),
                30
        );

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(estoqueRepository.findCardapio(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.of(item), PageRequest.of(0, 10), 1
                ));

        PaginaResponse<CardapioItemResponse> response =
                unidadeService.cardapio(1L, 1, 10);

        assertEquals(1, response.itens().size());
        assertEquals("Tapioca de queijo coalho", response.itens().get(0).nome());
        assertEquals(30, response.itens().get(0).disponivel());
        assertEquals(new BigDecimal("12.50"), response.itens().get(0).precoBase());
    }

    @Test
    void naoDeveRetornarCardapioDeUnidadeInativa() {
        Unidade unidade = new Unidade();
        unidade.setAtiva(false);

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        assertThrows(ApiException.class,
                () -> unidadeService.cardapio(1L, 1, 10));

        verifyNoInteractions(estoqueRepository);
    }

    @Test
    void deveRetornarEstoqueDaUnidadeAtiva() {
        Unidade unidade = new Unidade();
        unidade.setAtiva(true);

        EstoqueResponse item = new EstoqueResponse(
                10L,
                "Tapioca de queijo coalho",
                30,
                2,
                28,
                true
        );

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(estoqueRepository.findEstoqueDaUnidade(1L))
                .thenReturn(List.of(item));

        List<EstoqueResponse> response = unidadeService.estoque(1L);

        assertEquals(1, response.size());
        assertEquals(30, response.get(0).saldoFisico());
        assertEquals(2, response.get(0).reservado());
        assertEquals(28, response.get(0).disponivel());
        assertTrue(response.get(0).ofertadoNaUnidade());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverEstoque() {
        Unidade unidade = new Unidade();
        unidade.setAtiva(true);

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(estoqueRepository.findEstoqueDaUnidade(1L))
                .thenReturn(List.of());

        List<EstoqueResponse> response = unidadeService.estoque(1L);

        assertTrue(response.isEmpty());
    }

}

