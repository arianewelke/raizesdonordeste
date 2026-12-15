package com.arianewelke.raizesdonordeste.repository;

import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import com.arianewelke.raizesdonordeste.entity.Pedido;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.pedidoId = :id")
    Optional<Pedido> findByIdParaAtualizar(@Param("id") Long id);

    @Query("""
        select p from Pedido p
        where (:usuarioId is null or p.usuario.usuarioId = :usuarioId)
          and (:canal is null or p.canalPedido = :canal)
          and (:status is null or p.status = :status)
          and (:unidadeId is null or p.unidade.unidadeId = :unidadeId)
        order by p.criadoEm desc
        """)
    Page<Pedido> buscar(@Param("usuarioId") Long usuarioId,
                        @Param("canal") CanalPedido canal,
                        @Param("status") StatusPedido status,
                        @Param("unidadeId") Long unidadeId,
                        Pageable pageable);
}
