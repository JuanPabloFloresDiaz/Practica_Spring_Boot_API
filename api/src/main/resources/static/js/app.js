/*
*   CONTROLADOR DE USO GENERAL EN TODAS LAS PÁGINAS WEB.
*/

// Constante para establecer la ruta base del servidor de API.
const SERVER_URL = 'http://localhost:8085/api/';

/**
 * Guarda el token JWT en el almacenamiento local.
 * @param {string} token 
 */
function setAuthToken(token) {
    localStorage.setItem('jwtToken', token);
}

/**
 * Obtiene el token JWT del almacenamiento local.
 * @returns {string|null}
 */
function getAuthToken() {
    return localStorage.getItem('jwtToken');
}

/**
 * Elimina el token JWT del almacenamiento local (Cerrar sesión).
 */
function removeAuthToken() {
    localStorage.removeItem('jwtToken');
}

/**
 * Verifica si hay una sesión activa. Redirige al login si no la hay y la
 * página actual requiere autenticación.
 */
function checkAuthAndRedirect() {
    const token = getAuthToken();
    const currentPath = window.location.pathname;
    
    // Si no hay token y no estamos en la página de login, redirigir al login
    if (!token && currentPath !== '/login') {
        window.location.href = '/login';
    } else if (token && currentPath === '/login') {
        // Opcional: Si ya hay sesión iniciada y estamos en login, redirigir a dashboard
        window.location.href = '/dashboard';
    }
}

/**
 * Función asíncrona para intercambiar datos con el servidor, interceptando y validando JWT.
 * 
 * @param {string} endpoint - La ruta específica del servidor a la que se desea acceder (ej: 'usuarios/select').
 * @param {string} action - La acción a realizar ('GET', 'POST', 'PUT', 'DELETE', etc).
 * @param {Object|FormData} form - (opcional) Datos que serán enviados al servidor. Si es FormData o JSON.
 * @returns {Promise<Object>} Retorna una promesa con los datos en formato JSON.
 */
const fetchData = async (endpoint, action = 'GET', form = null) => {
    // Definimos las opciones por defecto de la petición
    const OPTIONS = {
        method: action.toUpperCase(),
        headers: {
            'Accept': 'application/json'
        }
    };

    // Obtenemos el token JWT y lo agregamos si existe
    const token = getAuthToken();
    if (token) {
        OPTIONS.headers['Authorization'] = `Bearer ${token}`;
    }

    // Procesamos el payload dependiendo si es FormData o JSON
    if (form) {
        if (form instanceof FormData) {
            // FormData es manejado nativamente por fetch (multipart/form-data)
            OPTIONS.body = form;
        } else {
            // Asumimos JSON
            OPTIONS.headers['Content-Type'] = 'application/json';
            OPTIONS.body = JSON.stringify(form);
        }
    }

    try {
        // Construimos la URL completa
        const url = new URL(SERVER_URL + endpoint);
        
        const response = await fetch(url.href, OPTIONS);

        // Si la respuesta es 401 Unauthorized o 403 Forbidden, el token expiró o es inválido
        if (response.status === 401 || response.status === 403) {
            console.warn('Sesión expirada o permisos insuficientes. Código:', response.status);
            removeAuthToken();
            window.location.href = '/login';
            return null;
        }

        // Si la respuesta no es OK lanza una advertencia en la consola
        if (!response.ok) {
             console.error(`Error HTTP: ${response.status} ${response.statusText}`, await response.text());
             return { error: true, status: response.status };
        }

        // Devolver la respuesta parseada en JSON
        return await response.json();
    } catch (error) {
        // Fallo de red (CORS, servidor caído, etc.)
        console.error('Error en la petición (fetchData):', error);
        return { error: true, message: "Error de red o conexión al servidor" };
    }
};

/**
 * Función genérica para mostrar notificaciones con SweetAlert (Opcional, se puede cambiar o abstraer)
 */
const showMessage = (type, text) => {
    // Ejemplo si usas una librería como SweetAlert.
    // Swal.fire({ icon: type, title: text });
    alert(`${type.toUpperCase()}:\n${text}`);
};

// Verificar la autenticación en cada carga de página
document.addEventListener('DOMContentLoaded', () => {
    // checkAuthAndRedirect();
});
