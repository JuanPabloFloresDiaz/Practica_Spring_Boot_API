import { fetchData } from '../utils/fetchData.js';

const RESOURCE = '/ordenes-despacho';

export const getOrdenes = async (page = 0, size = 10, sortField = 'fechaCreacion', sortDirection = 'desc') => {
    return await fetchData(`${RESOURCE}?page=${page}&size=${size}&sortField=${sortField}&sortDirection=${sortDirection}`, 'GET');
};

export const getEstadisticasOrdenes = async () => {
    return await fetchData(`${RESOURCE}/estadisticas`, 'GET');
};

export const createOrden = async (formulario) => {
    return await fetchData(RESOURCE, 'POST', formulario);
};

export const updateOrden = async (id, formulario) => {
    return await fetchData(`${RESOURCE}/${id}`, 'PUT', formulario);
};

export const deleteOrden = async (id) => {
    return await fetchData(`${RESOURCE}/${id}`, 'DELETE');
};
