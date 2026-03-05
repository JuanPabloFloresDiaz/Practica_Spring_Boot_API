package com.zafiro.api.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.zafiro.api.dto.usuarios.request.UsuariosRequest;
import com.zafiro.api.model.entity.Usuarios;

/**
 * Mapper para la entidad Usuarios.
 * Convierte entre la entidad Usuarios y sus respectivos DTOs de Request y
 * Response.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UsuariosMapper {

    /**
     * Convierte una entidad Usuarios a su DTO de respuesta.
     * 
     * @param usuario la entidad a convertir.
     * @return el DTO de respuesta.
     */
    com.zafiro.api.dto.usuarios.response.Usuarios toResponse(Usuarios usuario);

    /**
     * Convierte un DTO de creación de Usuarios a una entidad, ignorando los campos
     * de auditoría.
     * 
     * @param request el DTO de creación.
     * @return la nueva entidad.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaModificacion", ignore = true)
    @Mapping(target = "fechaEliminacion", ignore = true)
    @Mapping(target = "creadoPor", ignore = true)
    @Mapping(target = "modificadoPor", ignore = true)
    @Mapping(target = "eliminadoPor", ignore = true)
    Usuarios toEntity(UsuariosRequest request);

    /**
     * Actualiza una entidad Usuarios existente a partir de un DTO de actualización.
     * Los valores nulos en el DTO son ignorados.
     * 
     * @param request el DTO con la nueva información.
     * @param entity  la entidad existente a actualizar.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaModificacion", ignore = true)
    @Mapping(target = "fechaEliminacion", ignore = true)
    @Mapping(target = "creadoPor", ignore = true)
    @Mapping(target = "modificadoPor", ignore = true)
    @Mapping(target = "eliminadoPor", ignore = true)
    void updateEntityFromDto(UsuariosRequest request, @MappingTarget Usuarios entity);
}
