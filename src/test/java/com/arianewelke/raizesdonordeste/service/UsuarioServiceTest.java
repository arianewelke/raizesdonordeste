
package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.Usuario;
import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import com.arianewelke.raizesdonordeste.model.dto.UsuarioCadastroRequest;
import com.arianewelke.raizesdonordeste.model.dto.UsuarioResponse;
import com.arianewelke.raizesdonordeste.repository.UsuarioRepository;
import com.arianewelke.raizesdonordeste.exception.ApiException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void deveCadastrarUsuarioComDadosNormalizados() {
        UsuarioCadastroRequest request = new UsuarioCadastroRequest(
                " Maria Teste ",
                " MARIA@EXEMPLO.COM ",
                "Senha@123",
                true
        );

        when(usuarioRepository.existsByEmail("maria@exemplo.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("Senha@123"))
                .thenReturn("senha-criptografada");
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> {
                    Usuario usuario = invocation.getArgument(0);
                    usuario.setUsuarioId(1L);
                    return usuario;
                });

        UsuarioResponse response = usuarioService.cadastrar(request);

        assertEquals(1L, response.id());
        assertEquals("Maria Teste", response.nome());
        assertEquals("maria@exemplo.com", response.email());
        assertEquals(UsuarioPerfil.CLIENTE, response.perfil());
        assertTrue(response.consentimentoLgpd());

        verify(passwordEncoder).encode("Senha@123");
        verify(usuarioRepository).save(argThat(usuario ->
                usuario.getSenhaHash().equals("senha-criptografada")
                        && usuario.getPerfil() == UsuarioPerfil.CLIENTE
                        && usuario.getDataConsentimento() != null
        ));
    }

    @Test
    void naoDeveCadastrarEmailDuplicado() {
        UsuarioCadastroRequest request = new UsuarioCadastroRequest(
                "Maria Teste",
                "maria@exemplo.com",
                "Senha@123",
                true
        );

        when(usuarioRepository.existsByEmail("maria@exemplo.com"))
                .thenReturn(true);

        assertThrows(ApiException.class,
                () -> usuarioService.cadastrar(request));

        verify(usuarioRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void deveCadastrarSemConsentimentoLgpd() {
        UsuarioCadastroRequest request = new UsuarioCadastroRequest(
                "João Teste",
                "joao@exemplo.com",
                "Senha@123",
                false
        );

        when(usuarioRepository.existsByEmail("joao@exemplo.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("Senha@123"))
                .thenReturn("senha-criptografada");
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponse response = usuarioService.cadastrar(request);

        assertFalse(response.consentimentoLgpd());

        verify(usuarioRepository).save(argThat(usuario ->
                !usuario.isConsentimentoLgpd()
                        && usuario.getDataConsentimento() == null
        ));
    }

    @Test
    void deveBuscarUsuarioPorId() {
        Usuario usuario = new Usuario();
        usuario.setUsuarioId(1L);
        usuario.setNome("Maria Teste");
        usuario.setEmail("maria@exemplo.com");
        usuario.setPerfil(UsuarioPerfil.CLIENTE);
        usuario.setConsentimentoLgpd(true);

        when(usuarioRepository.findById(1L))
                .thenReturn(java.util.Optional.of(usuario));

        UsuarioResponse response = usuarioService.buscarPorId(1L);

        assertEquals(1L, response.id());
        assertEquals("Maria Teste", response.nome());
        assertEquals("maria@exemplo.com", response.email());
        assertEquals(UsuarioPerfil.CLIENTE, response.perfil());
        assertTrue(response.consentimentoLgpd());
    }

    @Test
    void deveLancarErroQuandoUsuarioNaoExistir() {
        when(usuarioRepository.findById(99L))
                .thenReturn(java.util.Optional.empty());

        assertThrows(ApiException.class,
                () -> usuarioService.buscarPorId(99L));
    }
}

