package com.zafiro.api.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.zafiro.api.model.entity.OrdenesDespacho;

/**
 * Repositorio para la entidad OrdenesDespacho.
 */
@Repository
public interface OrdenesDespachoRepository extends JpaRepository<OrdenesDespacho, UUID> {

    @Query("SELECT o FROM OrdenesDespacho o WHERE o.fechaEliminacion IS NULL")
    Page<OrdenesDespacho> findAllActive(Pageable pageable);

    @Query("SELECT o FROM OrdenesDespacho o WHERE o.fechaEliminacion IS NOT NULL")
    Page<OrdenesDespacho> findAllDeleted(Pageable pageable);

    @Query("SELECT o.estado, COUNT(o) FROM OrdenesDespacho o WHERE o.fechaEliminacion IS NULL GROUP BY o.estado")
    List<Object[]> countByEstado();
}
