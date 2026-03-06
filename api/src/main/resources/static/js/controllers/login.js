import { loginUsuario } from '../services/auth.service.js';
import { saveAuthData, getToken } from '../utils/auth.js';
import { sweetAlert } from '../utils/components.js';

document.addEventListener('DOMContentLoaded', () => {
    // Redirigir a dashboard si ya hay token
    if (getToken()) {
        window.location.href = '/dashboard';
    }

    const loginForm = document.getElementById('loginForm');

    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;

            const submitBtn = loginForm.querySelector('button');
            const originalText = submitBtn.textContent;
            submitBtn.textContent = 'Verificando...';
            submitBtn.disabled = true;

            try {
                const data = await loginUsuario({ username, password });

                if (!data.error && data.token) {
                    saveAuthData(data.token, { username: data.username, rol: data.rol });
                    window.location.href = '/dashboard';
                } else {
                    sweetAlert(2, data.message || 'Credenciales inválidas o error de servidor.');
                }
            } catch (error) {
                console.error("Error de Login:", error);
                sweetAlert(2, 'Error de red al intentar conectar con el servidor.');
            } finally {
                submitBtn.textContent = originalText;
                submitBtn.disabled = false;
            }
        });
    }
});
