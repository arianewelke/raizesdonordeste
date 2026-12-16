package com.arianewelke.raizesdonordeste.repository;

import com.arianewelke.raizesdonordeste.entity.AuditoriaLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditoriaLogRepository extends JpaRepository<AuditoriaLog, Long> {

    @Query("""
            select a from AuditoriaLog a
            where (:acao is null or a.acao = :acao)
            order by a.criadoEm desc, a.auditoriaLogId desc
            """)
    Page<AuditoriaLog> buscar(@Param("acao") String acao, Pageable pageable);
}
