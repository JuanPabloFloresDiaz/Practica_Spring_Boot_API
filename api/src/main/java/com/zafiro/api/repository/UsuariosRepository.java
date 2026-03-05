package com.zafiro.api.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.zafiro.api.model.entity.Usuarios;

/**
 * Repositorio para la entidad Usuarios.
 */
@Repository
public interface UsuariosRepository extends JpaRepository<Usuarios, UUID> {

    Optional<Usuarios> findByUsernameAndFechaEliminacionIsNull(String username);

    Optional<Usuarios> findByEmailAndFechaEliminacionIsNull(String email);

    @Query("SELECT u FROM Usuarios u WHERE u.fechaEliminacion IS NULL")
    Page<Usuarios> findAllActive(Pageable pageable);

    @Query("SELECT u FROM Usuarios u WHERE u.fechaEliminacion IS NOT NULL")
    Page<Usuarios> findAllDeleted(Pageable pageable);

    @Query("SELECT u FROM Usuarios u WHERE u.fechaEliminacion IS NULL")
    List<Usuarios> findAllActiveForSelect();

    @Query("SELECT COUNT(u) > 0 FROM Usuarios u WHERE (u.username = :username OR u.email = :email) AND u.fechaEliminacion IS NULL AND (u.id != :id OR :id IS NULL)")
    boolean existsByUsernameOrEmailAndIdNot(@Param("username") String username, @Param("email") String email,
            @Param("id") UUID id);
}
