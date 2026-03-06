import { fetchData } from '../utils/fetchData.js';

const RESOURCE = '/productos';

export const getProductos = async (page = 0, size = 10, sortField = 'fechaCreacion', sortDirection = 'desc') => {
    return await fetchData(`${RESOURCE}?page=${page}&size=${size}&sortField=${sortField}&sortDirection=${sortDirection}`, 'GET');
};

export const getProductosSelect = async () => {
    return await fetchData(`${RESOURCE}/select`, 'GET');
};

export const createProducto = async (formulario) => {
    return await fetchData(RESOURCE, 'POST', formulario);
};

export const updateProducto = async (id, formulario) => {
    return await fetchData(`${RESOURCE}/${id}`, 'PUT', formulario);
};

export const deleteProducto = async (id) => {
    return await fetchData(`${RESOURCE}/${id}`, 'DELETE');
};
