
package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.model.dto.PagamentoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoResponse;
import com.arianewelke.raizesdonordeste.entity.StatusPagamento;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import com.arianewelke.raizesdonordeste.service.PagamentoService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PagamentoController.class)
class PagamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PagamentoService pagamentoService;

    @Test
    void deveSolicitarPagamentoComSucesso() throws Exception {
        PagamentoResponse response = new PagamentoResponse(
                1L,
                1L,
                StatusPagamento.APROVADO,
                new BigDecimal("25.00"),
                "Pagamento aprovado",
                StatusPedido.CONFIRMADO,
                LocalDateTime.of(2026, 12, 17, 12, 5)
        );

        when(pagamentoService.pagar(any(PagamentoRequest.class), eq(5L)))
                .thenReturn(response);

        mockMvc.perform(post("/pagamentos")
                        .with(jwt().jwt(jwt -> jwt
                                .subject("5")
                                .claim("perfil", "CLIENTE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pedidoId": 1,
                                  "chaveIdempotencia": "pedido-1-tentativa-1",
                                  "simulacao": "APROVAR"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pagamentoId").value(1))
                .andExpect(jsonPath("$.pedidoId").value(1))
                .andExpect(jsonPath("$.status").value("APROVADO"))
                .andExpect(jsonPath("$.statusPedido").value("CONFIRMADO"));

        verify(pagamentoService).pagar(any(PagamentoRequest.class), eq(5L));
    }

    @Test
    void naoDeveSolicitarPagamentoSemPedidoId() throws Exception {
        mockMvc.perform(post("/pagamentos")
                        .with(jwt().jwt(jwt -> jwt
                                .subject("5")
                                .claim("perfil", "CLIENTE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chaveIdempotencia": "pedido-1-tentativa-1",
                                  "simulacao": "APROVAR"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void naoDeveSolicitarPagamentoSemChaveIdempotencia() throws Exception {
        mockMvc.perform(post("/pagamentos")
                        .with(jwt().jwt(jwt -> jwt
                                .subject("5")
                                .claim("perfil", "CLIENTE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pedidoId": 1,
                                  "simulacao": "APROVAR"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void naoDeveSolicitarPagamentoComChaveMaiorQue100Caracteres() throws Exception {
        String chave = "a".repeat(101);

        mockMvc.perform(post("/pagamentos")
                        .with(jwt().jwt(jwt -> jwt
                                .subject("5")
                                .claim("perfil", "CLIENTE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pedidoId": 1,
                                  "chaveIdempotencia": "%s",
                                  "simulacao": "APROVAR"
                                }
                                """.formatted(chave)))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(pagamentoService);
    }
}

