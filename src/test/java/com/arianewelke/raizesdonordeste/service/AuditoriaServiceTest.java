
package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.AuditoriaLog;
import com.arianewelke.raizesdonordeste.entity.Usuario;
import com.arianewelke.raizesdonordeste.model.dto.AuditoriaResponse;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.repository.AuditoriaLogRepository;
import com.arianewelke.raizesdonordeste.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceTest {

    @Mock
    private AuditoriaLogRepository auditoriaLogRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AuditoriaService auditoriaService;

    @Test
    void deveRegistrarLogDeAuditoria() {
        Usuario usuario = new Usuario();
        usuario.setUsuarioId(5L);

        when(usuarioRepository.getReferenceById(5L))
                .thenReturn(usuario);

        auditoriaService.registrar(
                5L,
                "CRIACAO_PEDIDO",
                "PEDIDO",
                10L,
                null,
                "Pedido criado"
        );

        ArgumentCaptor<AuditoriaLog> captor =
                ArgumentCaptor.forClass(AuditoriaLog.class);

        verify(auditoriaLogRepository).save(captor.capture());

        AuditoriaLog log = captor.getValue();

        assertEquals(usuario, log.getUsuario());
        assertEquals("CRIACAO_PEDIDO", log.getAcao());
        assertEquals("PEDIDO", log.getEntidade());
        assertEquals(10L, log.getEntidadeId());
        assertNull(log.getValorAntes());
        assertEquals("Pedido criado", log.getValorDepois());
        assertNotNull(log.getCriadoEm());
    }

    @Test
    void deveRegistrarAlteracaoComValoresAntesEDepois() {
        Usuario usuario = new Usuario();
        usuario.setUsuarioId(5L);

        when(usuarioRepository.getReferenceById(5L))
                .thenReturn(usuario);

        auditoriaService.registrar(
                5L,
                "ALTERACAO_STATUS",
                "PEDIDO",
                10L,
                "AGUARDANDO_PAGAMENTO",
                "CONFIRMADO"
        );

        ArgumentCaptor<AuditoriaLog> captor =
                ArgumentCaptor.forClass(AuditoriaLog.class);

        verify(auditoriaLogRepository).save(captor.capture());

        AuditoriaLog log = captor.getValue();

        assertEquals("AGUARDANDO_PAGAMENTO", log.getValorAntes());
        assertEquals("CONFIRMADO", log.getValorDepois());
    }

    @Test
    void deveBuscarUsuarioAoRegistrarAuditoria() {
        Usuario usuario = new Usuario();

        when(usuarioRepository.getReferenceById(5L))
                .thenReturn(usuario);

        auditoriaService.registrar(
                5L, "TESTE", "PEDIDO", 1L, null, "Registro"
        );

        verify(usuarioRepository).getReferenceById(5L);
        verify(auditoriaLogRepository).save(any(AuditoriaLog.class));
    }


    @Test
    void deveListarAuditoriasComPaginacao() {
        Usuario usuario = new Usuario();
        usuario.setUsuarioId(5L);

        AuditoriaLog log = new AuditoriaLog();
        log.setAuditoriaLogId(10L);
        log.setUsuario(usuario);
        log.setAcao("CRIACAO_PEDIDO");
        log.setEntidade("PEDIDO");
        log.setEntidadeId(1L);
        log.setValorAntes(null);
        log.setValorDepois("Pedido criado");
        log.setCriadoEm(LocalDateTime.now());

        Page<AuditoriaLog> pagina = new PageImpl<>(
                List.of(log),
                PageRequest.of(0, 10),
                1
        );

        when(auditoriaLogRepository.buscar(
                eq("CRIACAO_PEDIDO"), any(Pageable.class)
        )).thenReturn(pagina);

        PaginaResponse<AuditoriaResponse> response =
                auditoriaService.listar("CRIACAO_PEDIDO", 1, 10);

        assertEquals(1, response.itens().size());
        assertEquals(1, response.page());
        assertEquals(10, response.limit());
        assertEquals(1, response.total());
        assertEquals(1, response.totalPaginas());

        AuditoriaResponse item = response.itens().get(0);

        assertEquals(10L, item.id());
        assertEquals(5L, item.usuarioId());
        assertEquals("CRIACAO_PEDIDO", item.acao());
        assertEquals("PEDIDO", item.entidade());
    }

    @Test
    void deveListarAuditoriasSemFiltroDeAcao() {
        Page<AuditoriaLog> pagina = Page.empty(
                PageRequest.of(0, 5)
        );

        when(auditoriaLogRepository.buscar(
                isNull(), any(Pageable.class)
        )).thenReturn(pagina);

        PaginaResponse<AuditoriaResponse> response =
                auditoriaService.listar(null, 1, 5);

        assertTrue(response.itens().isEmpty());
        assertEquals(1, response.page());
        assertEquals(5, response.limit());
        assertEquals(0, response.total());

        verify(auditoriaLogRepository).buscar(
                isNull(), any(Pageable.class)
        );
    }

}

