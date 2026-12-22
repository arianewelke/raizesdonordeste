
package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.SecurityConfig;
import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import com.arianewelke.raizesdonordeste.model.dto.UsuarioCadastroRequest;
import com.arianewelke.raizesdonordeste.model.dto.UsuarioResponse;
import com.arianewelke.raizesdonordeste.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(UsuarioController.class)
@Import(SecurityConfig.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void deveCadastrarUsuario() throws Exception {
        UsuarioResponse response = new UsuarioResponse(
                1L, "Maria Teste", "maria@exemplo.com",
                UsuarioPerfil.CLIENTE, true
        );

        when(usuarioService.cadastrar(any(UsuarioCadastroRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/usuarios")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nome": "Maria Teste",
                                  "email": "maria@exemplo.com",
                                  "senha": "Senha@123",
                                  "consentimentoLgpd": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Maria Teste"))
                .andExpect(jsonPath("$.email").value("maria@exemplo.com"))
                .andExpect(jsonPath("$.perfil").value("CLIENTE"))
                .andExpect(jsonPath("$.consentimentoLgpd").value(true));

        verify(usuarioService).cadastrar(any(UsuarioCadastroRequest.class));
    }

    @Test
    void naoDeveCadastrarComNomeVazio() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nome": "",
                                  "email": "maria@exemplo.com",
                                  "senha": "Senha@123",
                                  "consentimentoLgpd": true
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void naoDeveCadastrarComEmailInvalido() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nome": "Maria Teste",
                                  "email": "email-invalido",
                                  "senha": "Senha@123",
                                  "consentimentoLgpd": true
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void naoDeveCadastrarComSenhaCurta() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nome": "Maria Teste",
                                  "email": "maria@exemplo.com",
                                  "senha": "1234567",
                                  "consentimentoLgpd": true
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveConsultarUsuarioLogado() throws Exception {
        UsuarioResponse response = new UsuarioResponse(
                5L, "Maria Teste", "maria@exemplo.com",
                UsuarioPerfil.CLIENTE, true
        );

        when(usuarioService.buscarPorId(5L)).thenReturn(response);

        mockMvc.perform(get("/usuarios/me")
                        .with(jwt().jwt(jwt -> jwt.subject("5"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nome").value("Maria Teste"))
                .andExpect(jsonPath("$.email").value("maria@exemplo.com"))
                .andExpect(jsonPath("$.perfil").value("CLIENTE"))
                .andExpect(jsonPath("$.consentimentoLgpd").value(true));

        verify(usuarioService).buscarPorId(5L);
    }

    @Test
    void naoDeveConsultarUsuarioSemAutenticacao() throws Exception {
        mockMvc.perform(get("/usuarios/me"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(usuarioService);
    }
}

