package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.AuditoriaLog;
import com.arianewelke.raizesdonordeste.model.dto.AuditoriaResponse;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.repository.AuditoriaLogRepository;
import com.arianewelke.raizesdonordeste.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaLogRepository auditoriaLogRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public void registrar(Long usuarioId, String acao, String entidade, Long entidadeId,
                          String antes, String depois) {
        AuditoriaLog log = new AuditoriaLog();
        log.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        log.setAcao(acao);
        log.setEntidade(entidade);
        log.setEntidadeId(entidadeId);
        log.setValorAntes(antes);
        log.setValorDepois(depois);
        log.setCriadoEm(LocalDateTime.now());
        auditoriaLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<AuditoriaResponse> listar(String acao, int page, int limit) {
        return PaginaResponse.de(auditoriaLogRepository
                .buscar(acao, PageRequest.of(page - 1, limit))
                .map(AuditoriaResponse::de));
    }
}
