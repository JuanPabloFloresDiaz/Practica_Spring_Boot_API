import { getUsuarios, createUsuario, updateUsuario, deleteUsuario } from '../services/usuario.service.js';
import { sweetAlert, confirmAction } from '../utils/components.js';
import { hasRole } from '../utils/auth.js';

let usuariosList = [];

document.addEventListener('DOMContentLoaded', () => {
    if (!hasRole('ROLE_ADMIN')) {
        sweetAlert(2, 'No tienes permisos para acceder a este módulo.');
        window.location.href = '/dashboard';
        return;
    }

    loadUsuarios();

    const btnCrear = document.getElementById('btnCrearUsuario');
    if (btnCrear) {
        btnCrear.addEventListener('click', openCreateModal);
    }

    const modal = document.getElementById('usuarioModal');
    const closeBtn = document.getElementById('closeModalBtn');
    const cancelBtn = document.getElementById('cancelModalBtn');

    if (closeBtn) closeBtn.addEventListener('click', closeModal);
    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);

    const form = document.getElementById('usuarioForm');
    if (form) {
        form.addEventListener('submit', handleFormSubmit);
    }
});

const loadUsuarios = async () => {
    const tbody = document.getElementById('usuariosTableBody');
    tbody.innerHTML = '<tr><td colspan="5" style="text-align: center;">Cargando usuarios...</td></tr>';

    try {
        const response = await getUsuarios();

        if (response.error) {
            tbody.innerHTML = `<tr><td colspan="5" style="text-align: center; color: red;">Error al cargar datos</td></tr>`;
            return;
        }

        const content = response.content || response.data || response;
        usuariosList = content;

        tbody.innerHTML = '';
        if (Array.isArray(content) && content.length > 0) {
            content.forEach(user => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${user.username || user.nombre || 'N/A'}</td>
                    <td>${user.email || 'N/A'}</td>
                    <td><span style="background-color: var(--background-light); padding: 0.25rem 0.5rem; border-radius: var(--radius-md); font-size: 0.75rem;">${user.rol}</span></td>
                    <td>
                        <span style="color: var(--accent-color); font-weight: 500;">Activo</span>
                    </td>
                    <td>
                        <button class="btn" style="background-color: transparent; border: 1px solid var(--border-color); color: var(--text-color);" onclick="window.editUser('${user.id}')">Editar</button>
                        <button class="btn" style="background-color: transparent; border: 1px solid var(--danger-color); color: var(--danger-color); margin-left: 0.5rem;" onclick="window.deleteUserAction('${user.id}')">Eliminar</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = `<tr><td colspan="5" style="text-align: center;">No hay usuarios registrados</td></tr>`;
        }
    } catch (error) {
        console.error('Error cargando usuarios', error);
        tbody.innerHTML = `<tr><td colspan="5" style="text-align: center; color: red;">Error al cargar datos</td></tr>`;
    }
};

const openCreateModal = () => {
    document.getElementById('modalTitle').textContent = 'Crear Usuario';
    document.getElementById('usuarioForm').reset();
    document.getElementById('usuarioId').value = '';
    document.getElementById('password').required = true;
    document.getElementById('activo').checked = true;
    document.getElementById('usuarioModal').style.display = 'block';
};

window.editUser = (id) => {
    const user = usuariosList.find(u => u.id === id);
    if (!user) return;

    document.getElementById('modalTitle').textContent = 'Editar Usuario';
    document.getElementById('usuarioForm').reset();

    document.getElementById('usuarioId').value = user.id;
    document.getElementById('username').value = user.nombre || user.username || '';
    document.getElementById('email').value = user.email || '';
    document.getElementById('password').required = false; // No es requerido en actualización
    document.getElementById('rol').value = user.rol || '';
    document.getElementById('activo').checked = user.activo !== false;
    const imagenUrlEl = document.getElementById('imagenUrl');
    if (imagenUrlEl) imagenUrlEl.value = user.imagenUrl || '';

    document.getElementById('usuarioModal').style.display = 'block';
};

window.deleteUserAction = async (id) => {
    const confirmation = await confirmAction('¿Está seguro de eliminar este usuario?');
    if (confirmation) {
        const res = await deleteUsuario(id);
        if (!res.error) {
            sweetAlert(1, 'Usuario eliminado correctamente');
            loadUsuarios();
        } else {
            sweetAlert(2, res.message || 'Error al eliminar');
        }
    }
};

const closeModal = () => {
    document.getElementById('usuarioModal').style.display = 'none';
};

const handleFormSubmit = async (e) => {
    e.preventDefault();

    const id = document.getElementById('usuarioId').value;
    const username = document.getElementById('username').value;
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const rol = document.getElementById('rol').value;
    const activo = document.getElementById('activo').checked;

    let imagenUrl = null;
    const imagenUrlEl = document.getElementById('imagenUrl');
    if (imagenUrlEl && imagenUrlEl.value.trim() !== '') {
        imagenUrl = imagenUrlEl.value.trim();
    }

    const payload = { username, email, rol, activo };
    if (imagenUrl) {
        payload.imagenUrl = imagenUrl;
    }
    if (password) {
        payload.password = password;
    }

    try {
        let response;
        if (id) {
            response = await updateUsuario(id, payload);
        } else {
            response = await createUsuario(payload);
        }

        if (!response.error) {
            sweetAlert(1, 'Usuario guardado correctamente');
            closeModal();
            loadUsuarios();
        } else {
            sweetAlert(2, response.message || 'Error al guardar');
        }
    } catch (error) {
        sweetAlert(2, 'Error de conexión');
    }
};
