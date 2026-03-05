package com.zafiro.api.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.zafiro.api.dto.productos.request.ProductosRequest;
import com.zafiro.api.model.entity.Productos;

/**
 * Mapper para la entidad Productos.
 * Convierte entre la entidad Productos y sus respectivos DTOs de Request y
 * Response.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductosMapper {

    /**
     * Convierte una entidad Productos a su DTO de respuesta.
     * 
     * @param producto la entidad a convertir.
     * @return el DTO de respuesta.
     */
    com.zafiro.api.dto.productos.response.Productos toResponse(Productos producto);

    /**
     * Convierte un DTO de creación de Productos a una entidad, ignorando los campos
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
    Productos toEntity(ProductosRequest request);

    /**
     * Actualiza una entidad Productos existente a partir de un DTO de
     * actualización.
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
    void updateEntityFromDto(ProductosRequest request, @MappingTarget Productos entity);
}
