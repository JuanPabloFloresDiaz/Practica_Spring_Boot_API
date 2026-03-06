import { getClientes, createCliente, updateCliente, deleteCliente } from '../services/cliente.service.js';
import { sweetAlert, confirmAction } from '../utils/components.js';

let clientesList = [];

document.addEventListener('DOMContentLoaded', () => {
    loadClientes();
    initMask();

    const btnCrear = document.getElementById('btnCrearCliente');
    if (btnCrear) {
        btnCrear.addEventListener('click', openCreateModal);
    }

    const modal = document.getElementById('clienteModal');
    const closeBtn = document.getElementById('closeModalBtn');
    const cancelBtn = document.getElementById('cancelModalBtn');

    if (closeBtn) closeBtn.addEventListener('click', closeModal);
    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);

    const form = document.getElementById('clienteForm');
    if (form) {
        form.addEventListener('submit', handleFormSubmit);
    }
});

const initMask = () => {
    // Verificar si VanillaTextMask está cargado
    if (typeof vanillaTextMask !== 'undefined') {
        const nrcInput = document.getElementById('nrc');
        if (nrcInput) {
            vanillaTextMask.maskInput({
                inputElement: nrcInput,
                mask: [/\d/, /\d/, /\d/, /\d/, /\d/, /\d/, '-', /\d/],
                guide: true,
                placeholderChar: '_'
            });
        }
    } else {
        console.warn('VanillaTextMask no está definido. Asegúrate de incluir la librería.');
    }
};

const loadClientes = async () => {
    const tbody = document.getElementById('clientesTableBody');
    tbody.innerHTML = '<tr><td colspan="5" style="text-align: center;">Cargando clientes...</td></tr>';

    try {
        const response = await getClientes();

        if (response.error) {
            tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; color: red;">Error al cargar datos</td></tr>`;
            return;
        }

        const content = response.content || response.data || response;
        clientesList = content;

        tbody.innerHTML = '';
        if (Array.isArray(content) && content.length > 0) {
            content.forEach(cliente => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${cliente.nombreComercial || 'N/A'}</td>
                    <td>${cliente.nrc || 'N/A'}</td>
                    <td>${cliente.contactoNombre || 'N/A'}</td>
                    <td>${cliente.direccion || 'N/A'}</td>
                    <td>
                        <button class="btn" style="background-color: transparent; border: 1px solid var(--border-color); color: var(--text-color);" onclick="window.editCliente('${cliente.id}')">Editar</button>
                        <button class="btn" style="background-color: transparent; border: 1px solid var(--danger-color); color: var(--danger-color); margin-left: 0.5rem;" onclick="window.deleteClienteAction('${cliente.id}')">Eliminar</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = `<tr><td colspan="5" style="text-align: center;">No hay clientes registrados</td></tr>`;
        }
    } catch (error) {
        console.error('Error cargando clientes', error);
        tbody.innerHTML = `<tr><td colspan="5" style="text-align: center; color: red;">Error al cargar datos</td></tr>`;
    }
};

const openCreateModal = () => {
    document.getElementById('modalTitle').textContent = 'Crear Cliente';
    document.getElementById('clienteForm').reset();
    document.getElementById('clienteId').value = '';
    document.getElementById('clienteModal').style.display = 'block';
};

window.editCliente = (id) => {
    const cliente = clientesList.find(c => c.id === id);
    if (!cliente) return;

    document.getElementById('modalTitle').textContent = 'Editar Cliente';
    document.getElementById('clienteForm').reset();

    document.getElementById('clienteId').value = cliente.id;
    document.getElementById('nombreComercial').value = cliente.nombreComercial || '';
    document.getElementById('nrc').value = cliente.nrc || '';
    document.getElementById('contactoNombre').value = cliente.contactoNombre || '';
    document.getElementById('direccion').value = cliente.direccion || '';

    document.getElementById('clienteModal').style.display = 'block';
};

window.deleteClienteAction = async (id) => {
    const confirmation = await confirmAction('¿Está seguro de eliminar este cliente?');
    if (confirmation) {
        const res = await deleteCliente(id);
        if (!res.error) {
            sweetAlert(1, 'Cliente eliminado correctamente');
            loadClientes();
        } else {
            sweetAlert(2, res.message || 'Error al eliminar');
        }
    }
};

const closeModal = () => {
    document.getElementById('clienteModal').style.display = 'none';
};

const handleFormSubmit = async (e) => {
    e.preventDefault();

    const id = document.getElementById('clienteId').value;
    const nombreComercial = document.getElementById('nombreComercial').value;
    const nrc = document.getElementById('nrc').value;
    const contactoNombre = document.getElementById('contactoNombre').value;
    const direccion = document.getElementById('direccion').value;

    const payload = { nombreComercial, nrc, contactoNombre, direccion };

    try {
        let response;
        if (id) {
            response = await updateCliente(id, payload);
        } else {
            response = await createCliente(payload);
        }

        if (!response.error) {
            sweetAlert(1, 'Cliente guardado correctamente');
            closeModal();
            loadClientes();
        } else {
            sweetAlert(2, response.message || 'Error al guardar');
        }
    } catch (error) {
        sweetAlert(2, 'Error de conexión');
    }
};
