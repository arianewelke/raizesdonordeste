
package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.SecurityConfig;
import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import com.arianewelke.raizesdonordeste.model.dto.LoginRequest;
import com.arianewelke.raizesdonordeste.model.dto.LoginResponse;
import com.arianewelke.raizesdonordeste.service.AuthService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void deveRealizarLoginComSucesso() throws Exception {
        LoginResponse response = new LoginResponse(
                "token-jwt-teste",
                "Bearer",
                3600,
                new LoginResponse.UsuarioLogin(
                        1L,
                        "Cliente Teste",
                        UsuarioPerfil.CLIENTE
                )
        );

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "cliente@raizes.com",
                                  "senha": "Senha@123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("token-jwt-teste"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.nome").value("Cliente Teste"))
                .andExpect(jsonPath("$.user.perfil").value("CLIENTE"));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    void naoDeveRealizarLoginComEmailInvalido() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "email-invalido",
                                  "senha": "Senha@123"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginSemEmail() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senha": "Senha@123"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(authService);
    }

    @Test
    void naoDeveRealizarLoginSemSenha() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "cliente@raizes.com"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(authService);
    }
}

