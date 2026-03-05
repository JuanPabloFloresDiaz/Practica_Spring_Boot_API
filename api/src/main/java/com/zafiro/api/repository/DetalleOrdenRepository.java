package com.zafiro.api.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.zafiro.api.model.entity.DetalleOrden;

/**
 * Repositorio para la entidad DetalleOrden.
 */
@Repository
public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, UUID> {

    @Query("SELECT d FROM DetalleOrden d WHERE d.fechaEliminacion IS NULL")
    Page<DetalleOrden> findAllActive(Pageable pageable);

    @Query("SELECT d FROM DetalleOrden d WHERE d.fechaEliminacion IS NOT NULL")
    Page<DetalleOrden> findAllDeleted(Pageable pageable);

    @Query("SELECT d FROM DetalleOrden d WHERE d.orden.id = :ordenId AND d.fechaEliminacion IS NULL")
    List<DetalleOrden> findByOrdenId(@Param("ordenId") UUID ordenId);
}
