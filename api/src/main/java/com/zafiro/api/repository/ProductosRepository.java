package com.zafiro.api.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.zafiro.api.model.entity.Productos;

/**
 * Repositorio para la entidad Productos.
 */
@Repository
public interface ProductosRepository extends JpaRepository<Productos, UUID> {

    @Query("SELECT p FROM Productos p WHERE p.fechaEliminacion IS NULL")
    Page<Productos> findAllActive(Pageable pageable);

    @Query("SELECT p FROM Productos p WHERE p.fechaEliminacion IS NOT NULL")
    Page<Productos> findAllDeleted(Pageable pageable);

    @Query("SELECT p FROM Productos p WHERE p.fechaEliminacion IS NULL AND p.stock > 0")
    List<Productos> findAllActiveWithStock();

    @Query("SELECT COUNT(p) > 0 FROM Productos p WHERE p.sku = :sku AND p.fechaEliminacion IS NULL AND (p.id != :id OR :id IS NULL)")
    boolean existsBySkuAndIdNot(@Param("sku") String sku, @Param("id") UUID id);
}
