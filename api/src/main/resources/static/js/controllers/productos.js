import { getProductos, createProducto, updateProducto, deleteProducto } from '../services/producto.service.js';
import { sweetAlert, confirmAction } from '../utils/components.js';

let productosList = [];

document.addEventListener('DOMContentLoaded', () => {
    loadProductos();

    const btnCrear = document.getElementById('btnCrearProducto');
    if (btnCrear) {
        btnCrear.addEventListener('click', openCreateModal);
    }

    const modal = document.getElementById('productoModal');
    const closeBtn = document.getElementById('closeModalBtn');
    const cancelBtn = document.getElementById('cancelModalBtn');

    if (closeBtn) closeBtn.addEventListener('click', closeModal);
    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);

    const form = document.getElementById('productoForm');
    if (form) {
        form.addEventListener('submit', handleFormSubmit);
    }
});

const loadProductos = async () => {
    const tbody = document.getElementById('productosTableBody');
    tbody.innerHTML = '<tr><td colspan="6" style="text-align: center;">Cargando productos...</td></tr>';

    try {
        const response = await getProductos();

        if (response.error) {
            tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; color: red;">Error al cargar datos</td></tr>`;
            return;
        }

        const content = response.content || response.data || response;
        productosList = content;

        tbody.innerHTML = '';
        if (Array.isArray(content) && content.length > 0) {
            content.forEach(prod => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${prod.sku || 'N/A'}</td>
                    <td>${prod.nombre || 'N/A'}</td>
                    <td>${prod.descripcion || 'N/A'}</td>
                    <td>$${parseFloat(prod.precio).toFixed(2) || '0.00'}</td>
                    <td>${prod.stock || '0'}</td>
                    <td>
                        <button class="btn" style="background-color: transparent; border: 1px solid var(--border-color); color: var(--text-color);" onclick="window.editProducto('${prod.id}')">Editar</button>
                        <button class="btn" style="background-color: transparent; border: 1px solid var(--danger-color); color: var(--danger-color); margin-left: 0.5rem;" onclick="window.deleteProductoAction('${prod.id}')">Eliminar</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = `<tr><td colspan="6" style="text-align: center;">No hay productos registrados</td></tr>`;
        }
    } catch (error) {
        console.error('Error cargando productos', error);
        tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; color: red;">Error al cargar datos</td></tr>`;
    }
};

const openCreateModal = () => {
    document.getElementById('modalTitle').textContent = 'Crear Producto';
    document.getElementById('productoForm').reset();
    document.getElementById('productoId').value = '';
    document.getElementById('productoModal').style.display = 'block';
};

window.editProducto = (id) => {
    const prod = productosList.find(p => p.id === id);
    if (!prod) return;

    document.getElementById('modalTitle').textContent = 'Editar Producto';
    document.getElementById('productoForm').reset();

    document.getElementById('productoId').value = prod.id;
    document.getElementById('sku').value = prod.sku || '';
    document.getElementById('nombre').value = prod.nombre || '';
    document.getElementById('descripcion').value = prod.descripcion || '';
    document.getElementById('precio').value = prod.precio || 0;
    document.getElementById('stock').value = prod.stock || 0;
    const imagenUrlEl = document.getElementById('imagenUrl');
    if (imagenUrlEl) imagenUrlEl.value = prod.imagenUrl || '';

    document.getElementById('productoModal').style.display = 'block';
};

window.deleteProductoAction = async (id) => {
    const confirmation = await confirmAction('¿Está seguro de eliminar este producto?');
    if (confirmation) {
        const res = await deleteProducto(id);
        if (!res.error) {
            sweetAlert(1, 'Producto eliminado correctamente');
            loadProductos();
        } else {
            sweetAlert(2, res.message || 'Error al eliminar');
        }
    }
};

const closeModal = () => {
    document.getElementById('productoModal').style.display = 'none';
};

const handleFormSubmit = async (e) => {
    e.preventDefault();

    const id = document.getElementById('productoId').value;
    const sku = document.getElementById('sku').value;
    const nombre = document.getElementById('nombre').value;
    const descripcion = document.getElementById('descripcion').value;
    const precio = document.getElementById('precio').value;
    const stock = document.getElementById('stock').value;

    let imagenUrl = null;
    const imagenUrlEl = document.getElementById('imagenUrl');
    if (imagenUrlEl && imagenUrlEl.value.trim() !== '') {
        imagenUrl = imagenUrlEl.value.trim();
    }

    const payload = { sku, nombre, descripcion, precio, stock };
    if (imagenUrl) {
        payload.imagenUrl = imagenUrl;
    }

    try {
        let response;
        if (id) {
            response = await updateProducto(id, payload);
        } else {
            response = await createProducto(payload);
        }

        if (!response.error) {
            sweetAlert(1, 'Producto guardado correctamente');
            closeModal();
            loadProductos();
        } else {
            sweetAlert(2, response.message || 'Error al guardar');
        }
    } catch (error) {
        sweetAlert(2, 'Error de conexión');
    }
};
