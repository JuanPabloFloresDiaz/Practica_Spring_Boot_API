package com.zafiro.api.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.zafiro.api.model.entity.Clientes;

/**
 * Repositorio para la entidad Clientes.
 */
@Repository
public interface ClientesRepository extends JpaRepository<Clientes, UUID> {

    @Query("SELECT c FROM Clientes c WHERE c.fechaEliminacion IS NULL")
    Page<Clientes> findAllActive(Pageable pageable);

    @Query("SELECT c FROM Clientes c WHERE c.fechaEliminacion IS NOT NULL")
    Page<Clientes> findAllDeleted(Pageable pageable);

    @Query("SELECT c FROM Clientes c WHERE c.fechaEliminacion IS NULL")
    List<Clientes> findAllActiveForSelect();

    @Query("SELECT COUNT(c) > 0 FROM Clientes c WHERE c.nrc = :nrc AND c.fechaEliminacion IS NULL AND (c.id != :id OR :id IS NULL)")
    boolean existsByNrcAndIdNot(@Param("nrc") String nrc, @Param("id") UUID id);
}
