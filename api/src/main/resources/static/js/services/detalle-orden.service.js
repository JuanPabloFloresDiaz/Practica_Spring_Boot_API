import { fetchData } from '../utils/fetchData.js';

const API_URL = '/api/detalles-orden';

export const getDetallesByOrdenId = async (ordenId) => {
    return await fetchData(`${API_URL}/orden/${ordenId}`, 'GET');
};

export const createDetalle = async (payload) => {
    return await fetchData(API_URL, 'POST', payload);
};

export const updateDetalle = async (id, payload) => {
    return await fetchData(`${API_URL}/${id}`, 'PUT', payload);
};

export const deleteDetalle = async (id) => {
    return await fetchData(`${API_URL}/${id}`, 'DELETE');
};
