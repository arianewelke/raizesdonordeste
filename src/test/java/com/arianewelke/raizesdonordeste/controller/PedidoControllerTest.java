
package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import com.arianewelke.raizesdonordeste.model.dto.*;
import com.arianewelke.raizesdonordeste.service.PedidoService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PedidoController.class)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    private Jwt jwtCliente() {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("5")
                .claim("perfil", "CLIENTE")
                .build();
    }

    @Test
    void deveCriarPedido() throws Exception {
        PedidoResponse response = new PedidoResponse(
                1L,
                StatusPedido.AGUARDANDO_PAGAMENTO,
                CanalPedido.BALCAO,
                1L,
                new java.math.BigDecimal("25.00"),
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now().plusMinutes(15),
                java.util.List.of()
        );

        when(pedidoService.criar(any(), eq(5L)))
                .thenReturn(response);

        mockMvc.perform(post("/pedidos")
                        .with(jwt().jwt(jwtCliente()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "unidadeId": 1,
                                  "canalPedido": "BALCAO",
                                  "itens": [
                                    {
                                      "produtoId": 10,
                                      "quantidade": 2
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pedidoId").value(1))
                .andExpect(jsonPath("$.status")
                        .value("AGUARDANDO_PAGAMENTO"));

        verify(pedidoService).criar(any(), eq(5L));
    }

    @Test
    void naoDeveCriarPedidoComQuantidadeInvalida() throws Exception {
        mockMvc.perform(post("/pedidos")
                        .with(jwt().jwt(jwtCliente()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "unidadeId": 1,
                                  "canalPedido": "BALCAO",
                                  "itens": [
                                    {
                                      "produtoId": 10,
                                      "quantidade": 0
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void deveBuscarPedidoPorId() throws Exception {
        PedidoResponse response = new PedidoResponse(
                1L,
                StatusPedido.AGUARDANDO_PAGAMENTO,
                CanalPedido.BALCAO,
                1L,
                new java.math.BigDecimal("25.00"),
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now().plusMinutes(15),
                java.util.List.of()
        );

        when(pedidoService.buscarPorId(
                eq(1L), eq(5L), eq(UsuarioPerfil.CLIENTE)
        )).thenReturn(response);

        mockMvc.perform(get("/pedidos/1")
                        .with(jwt().jwt(jwtCliente())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pedidoId").value(1));

        verify(pedidoService).buscarPorId(
                1L, 5L, UsuarioPerfil.CLIENTE
        );
    }

    @Test
    void deveCancelarPedido() throws Exception {
        PedidoResponse response = new PedidoResponse(
                1L,
                StatusPedido.CANCELADO,
                CanalPedido.BALCAO,
                1L,
                new java.math.BigDecimal("25.00"),
                java.time.LocalDateTime.now(),
                null,
                java.util.List.of()
        );

        when(pedidoService.cancelar(
                eq(1L), eq(5L), eq(UsuarioPerfil.CLIENTE)
        )).thenReturn(response);

        mockMvc.perform(post("/pedidos/1/cancelamento")
                        .with(jwt().jwt(jwtCliente())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
    }
}

