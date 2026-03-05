package com.zafiro.api.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.zafiro.api.dto.detalleorden.request.DetalleOrdenRequest;
import com.zafiro.api.model.entity.DetalleOrden;

/**
 * Mapper para la entidad DetalleOrden.
 * Convierte entre la entidad DetalleOrden y sus respectivos DTOs de Request y
 * Response.
 * Utiliza OrdenesDespachoMapper y ProductosMapper para mapear entidades
 * relacionadas.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = { OrdenesDespachoMapper.class,
        ProductosMapper.class })
public interface DetalleOrdenMapper {

    /**
     * Convierte una entidad DetalleOrden a su DTO de respuesta.
     * 
     * @param detalle la entidad a convertir.
     * @return el DTO de respuesta.
     */
    com.zafiro.api.dto.detalleorden.response.DetalleOrden toResponse(DetalleOrden detalle);

    /**
     * Convierte un DTO de creación de DetalleOrden a una entidad, ignorando campos
     * de auditoría y
     * relaciones, asegurando que se construyan correctamente después en el servicio
     * correspondiente.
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
    @Mapping(target = "orden", ignore = true)
    @Mapping(target = "producto", ignore = true)
    DetalleOrden toEntity(DetalleOrdenRequest request);

    /**
     * Actualiza una entidad DetalleOrden existente a partir de un DTO de
     * actualización.
     * Los valores nulos en el DTO son ignorados, además de omitir entidades
     * relacionales.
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
    @Mapping(target = "orden", ignore = true)
    @Mapping(target = "producto", ignore = true)
    void updateEntityFromDto(DetalleOrdenRequest request, @MappingTarget DetalleOrden entity);
}
