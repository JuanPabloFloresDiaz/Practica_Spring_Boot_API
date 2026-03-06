import { fetchData } from '../utils/fetchData.js';

const RESOURCE = '/auth';

export const loginUsuario = async (credentials) => {
    return await fetchData(`${RESOURCE}/login`, 'POST', credentials);
};
