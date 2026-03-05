package com.zafiro.api.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.zafiro.api.dto.ordenesdespacho.request.OrdenesDespachoRequest;
import com.zafiro.api.dto.ordenesdespacho.response.OrdenDespacho;
import com.zafiro.api.model.entity.OrdenesDespacho;

/**
 * Mapper para la entidad OrdenesDespacho.
 * Convierte entre la entidad OrdenesDespacho y sus respectivos DTOs de Request
 * y Response.
 * Utiliza ClientesMapper y UsuariosMapper para transformar las entidades
 * relacionadas de respuesta.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = { ClientesMapper.class, UsuariosMapper.class })
public interface OrdenesDespachoMapper {

    /**
     * Convierte una entidad OrdenesDespacho a su DTO de respuesta.
     * 
     * @param orden la entidad a convertir.
     * @return el DTO de respuesta.
     */
    OrdenDespacho toResponse(OrdenesDespacho orden);

    /**
     * Convierte un DTO de creación de OrdenesDespacho a una entidad, ignorando los
     * campos de auditoría,
     * y los campos relacionales, ya que deben asginarse y validarse mediante el
     * servicio posteriormente.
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
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    OrdenesDespacho toEntity(OrdenesDespachoRequest request);

    /**
     * Actualiza una entidad OrdenesDespacho existente a partir de un DTO de
     * actualización.
     * Los valores nulos en el DTO son ignorados, además de los campos de auditoría
     * y relaciones.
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
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    void updateEntityFromDto(OrdenesDespachoRequest request, @MappingTarget OrdenesDespacho entity);
}
