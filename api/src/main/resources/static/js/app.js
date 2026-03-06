import { checkAuthAndRedirect, hasRole, logout } from './utils/auth.js';

document.addEventListener('DOMContentLoaded', () => {
    checkAuthAndRedirect();

    // Mostrar menú de usuarios solo si es admin
    const navUsuarios = document.getElementById('nav-usuarios');
    if (navUsuarios && hasRole('ROLE_ADMIN')) {
        navUsuarios.style.display = 'block';
    }

    // Opcional: listener global para cerrar sesión (si tuvieras un botón)
    const btnLogout = document.getElementById('btn-logout');
    if (btnLogout) {
        btnLogout.addEventListener('click', (e) => {
            e.preventDefault();
            logout();
        });
    }
});
