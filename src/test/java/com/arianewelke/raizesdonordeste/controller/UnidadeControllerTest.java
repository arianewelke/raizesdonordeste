
package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.SecurityConfig;
import com.arianewelke.raizesdonordeste.entity.TipoMovimentacao;
import com.arianewelke.raizesdonordeste.model.dto.*;
import com.arianewelke.raizesdonordeste.service.UnidadeService;
import com.arianewelke.raizesdonordeste.service.EstoqueService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UnidadeController.class)
@Import(SecurityConfig.class)
class UnidadeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UnidadeService unidadeService;

    @MockitoBean
    private EstoqueService estoqueService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private SimpleGrantedAuthority gerente() {
        return new SimpleGrantedAuthority("ROLE_GERENTE");
    }

    private SimpleGrantedAuthority cozinha() {
        return new SimpleGrantedAuthority("ROLE_COZINHA");
    }

    private SimpleGrantedAuthority cliente() {
        return new SimpleGrantedAuthority("ROLE_CLIENTE");
    }

    @Test
    void deveListarUnidades() throws Exception {
        UnidadeResponse unidade =
                new UnidadeResponse(1L, "Raízes Boa Viagem", "Recife");

        PaginaResponse<UnidadeResponse> response =
                new PaginaResponse<>(List.of(unidade), 1, 10, 1, 1);

        when(unidadeService.listar(1, 10)).thenReturn(response);

        mockMvc.perform(get("/unidades")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].id").value(1))
                .andExpect(jsonPath("$.itens[0].nome").value("Raízes Boa Viagem"));

        verify(unidadeService).listar(1, 10);
    }

    @Test
    void deveAjustarPaginacaoDaListagem() throws Exception {
        when(unidadeService.listar(1, 100))
                .thenReturn(new PaginaResponse<>(List.of(), 1, 100, 0, 0));

        mockMvc.perform(get("/unidades")
                        .param("page", "0")
                        .param("limit", "150")
                        .with(jwt()))
                .andExpect(status().isOk());

        verify(unidadeService).listar(1, 100);
    }

    @Test
    void deveConsultarCardapio() throws Exception {
        CardapioItemResponse item = new CardapioItemResponse(
                10L, "Tapioca de queijo coalho",
                "Tapioca recheada com queijo coalho",
                new BigDecimal("12.50"), 30
        );

        when(unidadeService.cardapio(1L, 1, 10))
                .thenReturn(new PaginaResponse<>(List.of(item), 1, 10, 1, 1));

        mockMvc.perform(get("/unidades/1/cardapio")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].produtoId").value(10))
                .andExpect(jsonPath("$.itens[0].disponivel").value(30));

        verify(unidadeService).cardapio(1L, 1, 10);
    }

    @Test
    void deveConsultarEstoqueComoGerente() throws Exception {
        EstoqueResponse estoque = new EstoqueResponse(
                10L, "Tapioca", 30, 2, 28, true
        );

        when(unidadeService.estoque(1L)).thenReturn(List.of(estoque));

        mockMvc.perform(get("/unidades/1/estoque")
                        .with(jwt().authorities(gerente())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].produtoId").value(10))
                .andExpect(jsonPath("$[0].saldoFisico").value(30))
                .andExpect(jsonPath("$[0].disponivel").value(28));

        verify(unidadeService).estoque(1L);
    }

    @Test
    void deveConsultarEstoqueComoCozinha() throws Exception {
        when(unidadeService.estoque(1L)).thenReturn(List.of());

        mockMvc.perform(get("/unidades/1/estoque")
                        .with(jwt().authorities(cozinha())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(unidadeService).estoque(1L);
    }

    @Test
    void naoDevePermitirConsultaDeEstoqueParaCliente() throws Exception {
        mockMvc.perform(get("/unidades/1/estoque")
                        .with(jwt().authorities(cliente())))
                .andExpect(status().isForbidden());

        verifyNoInteractions(unidadeService);
    }

    @Test
    void deveAjustarEstoqueComoCozinha() throws Exception {
        EstoqueResponse response = new EstoqueResponse(
                10L, "Tapioca", 40, 2, 38, true
        );

        when(estoqueService.ajustar(
                eq(1L), eq(10L), any(AjusteEstoqueRequest.class), eq(5L)
        )).thenReturn(response);

        mockMvc.perform(patch("/unidades/1/estoque/10")
                        .with(jwt().jwt(jwt -> jwt.subject("5"))
                                .authorities(cozinha()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "ENTRADA",
                                  "quantidade": 10,
                                  "motivo": "Reposição de estoque"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoFisico").value(40))
                .andExpect(jsonPath("$.disponivel").value(38));

        verify(estoqueService).ajustar(
                eq(1L), eq(10L), any(AjusteEstoqueRequest.class), eq(5L)
        );
    }

    @Test
    void naoDeveAjustarEstoqueComQuantidadeInvalida() throws Exception {
        mockMvc.perform(patch("/unidades/1/estoque/10")
                        .with(jwt().jwt(jwt -> jwt.subject("5"))
                                .authorities(gerente()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "ENTRADA",
                                  "quantidade": 0,
                                  "motivo": "Reposição"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(estoqueService);
    }

    @Test
    void naoDevePermitirAjusteDeEstoqueParaCliente() throws Exception {
        mockMvc.perform(patch("/unidades/1/estoque/10")
                        .with(jwt().jwt(jwt -> jwt.subject("5"))
                                .authorities(cliente()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipo": "ENTRADA",
                                  "quantidade": 10,
                                  "motivo": "Reposição"
                                }
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(estoqueService);
    }

    @Test
    void deveAceitarAjusteDeEstoqueComQuantidadeUm() throws Exception {
        when(estoqueService.ajustar(eq(1L), eq(10L), any(AjusteEstoqueRequest.class), eq(5L)))
                .thenReturn(new EstoqueResponse(10L, "Tapioca", 29, 0, 29, true));

        mockMvc.perform(patch("/unidades/1/estoque/10")
                        .with(jwt().jwt(jwt -> jwt.subject("5"))
                                .authorities(gerente()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "tipo": "SAIDA",
                              "quantidade": 1,
                              "motivo": "Perda"
                            }
                            """))
                .andExpect(status().isOk());

        verify(estoqueService).ajustar(eq(1L), eq(10L), any(AjusteEstoqueRequest.class), eq(5L));
    }

    @Test
    void deveRetornar404EmJsonParaRotaInexistente() throws Exception {
        mockMvc.perform(get("/unidadess").with(jwt().authorities(gerente())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("RECURSO_NAO_ENCONTRADO"));
    }

    @Test
    void deveRetornar405EmJsonParaMetodoNaoSuportado() throws Exception {
        mockMvc.perform(delete("/unidades").with(jwt().authorities(gerente())))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METODO_NAO_PERMITIDO"));
    }

    @Test
    void deveRetornar415EmJsonParaCorpoQueNaoEJson() throws Exception {
        mockMvc.perform(patch("/unidades/1/estoque/10")
                        .with(jwt().jwt(jwt -> jwt.subject("5")).authorities(gerente()))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("quantidade=1"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.error").value("FORMATO_NAO_SUPORTADO"));

        verifyNoInteractions(estoqueService);
    }
}

