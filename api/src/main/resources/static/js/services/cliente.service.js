import { fetchData } from '../utils/fetchData.js';

const RESOURCE = '/clientes';

export const getClientes = async (page = 0, size = 10, sortField = 'fechaCreacion', sortDirection = 'desc') => {
    return await fetchData(`${RESOURCE}?page=${page}&size=${size}&sortField=${sortField}&sortDirection=${sortDirection}`, 'GET');
};

export const getClientesSelect = async () => {
    return await fetchData(`${RESOURCE}/select`, 'GET');
};

export const createCliente = async (formulario) => {
    return await fetchData(RESOURCE, 'POST', formulario);
};

export const updateCliente = async (id, formulario) => {
    return await fetchData(`${RESOURCE}/${id}`, 'PUT', formulario);
};

export const deleteCliente = async (id) => {
    return await fetchData(`${RESOURCE}/${id}`, 'DELETE');
};
