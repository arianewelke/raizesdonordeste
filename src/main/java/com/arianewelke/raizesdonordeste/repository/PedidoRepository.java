package com.arianewelke.raizesdonordeste.repository;

import com.arianewelke.raizesdonordeste.entity.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.pedidoId = :id")
    Optional<Pedido> findByIdParaAtualizar(@Param("id") Long id);
}
