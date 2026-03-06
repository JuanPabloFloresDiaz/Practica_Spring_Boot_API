import { getToken, removeAuthToken } from './auth.js';

const SERVER_URL = 'http://localhost:8085/api';

export const fetchData = async (endpoint, action = 'GET', form = null) => {
    const OPTIONS = {
        method: action.toUpperCase(),
        headers: {
            'Accept': 'application/json'
        }
    };

    const token = getToken();
    if (token) {
        OPTIONS.headers['Authorization'] = `Bearer ${token}`;
    }

    if (form) {
        if (form instanceof FormData) {
            OPTIONS.body = form;
        } else {
            OPTIONS.headers['Content-Type'] = 'application/json';
            OPTIONS.body = JSON.stringify(form);
        }
    }

    try {
        const url = new URL(SERVER_URL + endpoint);
        const response = await fetch(url.href, OPTIONS);

        if (response.status === 401 || response.status === 403) {
            console.warn('Sesión expirada o permisos insuficientes.');
            removeAuthToken();
            window.location.href = '/login';
            return { error: true, status: response.status, message: 'No Autorizado' };
        }

        if (!response.ok) {
            const errText = await response.text();
            console.error(`Error HTTP: ${response.status}`, errText);
            return { error: true, status: response.status, message: errText };
        }

        const text = await response.text();
        return text ? JSON.parse(text) : {};
    } catch (error) {
        console.error('Error en la petición (fetchData):', error);
        return { error: true, message: "Error de red o conexión al servidor" };
    }
};
