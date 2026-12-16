package com.arianewelke.raizesdonordeste.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_log")
@Getter
@Setter
public class AuditoriaLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auditoria_log_id")
    private Long auditoriaLogId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private String acao;
    private String entidade;
    private Long entidadeId;

    @Column(columnDefinition = "TEXT")
    private String valorAntes;

    @Column(columnDefinition = "TEXT")
    private String valorDepois;

    private LocalDateTime criadoEm;
}
