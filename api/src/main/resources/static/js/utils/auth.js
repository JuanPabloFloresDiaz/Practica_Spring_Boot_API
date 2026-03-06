export const saveAuthData = (token, usuario) => {
    localStorage.setItem('jwtToken', token);
    localStorage.setItem('userData', JSON.stringify(usuario));
};

export const getToken = () => {
    return localStorage.getItem('jwtToken');
};

export const getUserData = () => {
    const userData = localStorage.getItem('userData');
    return userData ? JSON.parse(userData) : null;
};

export const isAuthenticated = () => {
    return !!getToken();
};

export const removeAuthToken = () => {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userData');
};

export const logout = () => {
    removeAuthToken();
    window.location.href = '/login';
};

export const getUserRole = () => {
    const usuario = getUserData();
    return usuario?.rol || null;
};

export const hasRole = (roleName) => {
    const userRole = getUserRole();
    if (Array.isArray(userRole)) {
        return userRole.includes(roleName);
    }
    return userRole === roleName;
};

export const checkAuthAndRedirect = () => {
    const token = getToken();
    const currentPath = window.location.pathname;

    if (!token && currentPath !== '/login') {
        window.location.href = '/login';
    } else if (token && currentPath === '/login') {
        window.location.href = '/dashboard';
    }
};
