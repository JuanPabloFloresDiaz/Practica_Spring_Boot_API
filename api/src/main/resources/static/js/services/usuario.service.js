import { fetchData } from '../utils/fetchData.js';

const RESOURCE = '/usuarios';

export const getUsuarios = async (page = 0, size = 10, sortField = 'fechaCreacion', sortDirection = 'desc') => {
    return await fetchData(`${RESOURCE}?page=${page}&size=${size}&sortField=${sortField}&sortDirection=${sortDirection}`, 'GET');
};

export const getUsuariosSelect = async () => {
    return await fetchData(`${RESOURCE}/select`, 'GET');
};

export const createUsuario = async (formulario) => {
    return await fetchData(RESOURCE, 'POST', formulario);
};

export const updateUsuario = async (id, formulario) => {
    return await fetchData(`${RESOURCE}/${id}`, 'PUT', formulario);
};

export const deleteUsuario = async (id) => {
    return await fetchData(`${RESOURCE}/${id}`, 'DELETE');
};
