
package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.SecurityConfig;
import com.arianewelke.raizesdonordeste.model.dto.AuditoriaResponse;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.service.AuditoriaService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuditoriaController.class)
@Import(SecurityConfig.class)
class AuditoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuditoriaService auditoriaService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void deveListarAuditoriasComoGerente() throws Exception {
        AuditoriaResponse auditoria = new AuditoriaResponse(
                1L, 4L, "CANCELAR_PEDIDO", "PEDIDO", 1L,
                "status=CONFIRMADO",
                "status=CANCELADO, estorno simulado",
                LocalDateTime.of(2026, 12, 17, 12, 30)
        );

        PaginaResponse<AuditoriaResponse> response =
                new PaginaResponse<>(List.of(auditoria), 1, 10, 1, 1);

        when(auditoriaService.listar(null, 1, 10)).thenReturn(response);

        mockMvc.perform(get("/auditoria")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_GERENTE")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].id").value(1))
                .andExpect(jsonPath("$.itens[0].acao").value("CANCELAR_PEDIDO"))
                .andExpect(jsonPath("$.itens[0].entidade").value("PEDIDO"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.limit").value(10));

        verify(auditoriaService).listar(null, 1, 10);
    }

    @Test
    void deveFiltrarAuditoriasPorAcao() throws Exception {
        PaginaResponse<AuditoriaResponse> response =
                new PaginaResponse<>(List.of(), 1, 10, 0, 0);

        when(auditoriaService.listar("AJUSTE_ESTOQUE", 1, 10))
                .thenReturn(response);

        mockMvc.perform(get("/auditoria")
                        .param("acao", "AJUSTE_ESTOQUE")
                .with(jwt().authorities(
                        new SimpleGrantedAuthority("ROLE_GERENTE")
                )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens").isEmpty());

        verify(auditoriaService).listar("AJUSTE_ESTOQUE", 1, 10);
    }

    @Test
    void deveAjustarParametrosDePaginacao() throws Exception {
        PaginaResponse<AuditoriaResponse> response =
                new PaginaResponse<>(List.of(), 1, 100, 0, 0);

        when(auditoriaService.listar(null, 1, 100)).thenReturn(response);

        mockMvc.perform(get("/auditoria")
                        .param("page", "0")
                        .param("limit", "150")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_GERENTE")
                        )))
                .andExpect(status().isOk());

        verify(auditoriaService).listar(null, 1, 100);
    }

    @Test
    void naoDevePermitirAcessoParaCliente() throws Exception {
        mockMvc.perform(get("/auditoria")
                .with(jwt().authorities(
                        new SimpleGrantedAuthority("ROLE_CLIENTE")
                )))
                .andExpect(status().isForbidden());

        verifyNoInteractions(auditoriaService);
    }
}

