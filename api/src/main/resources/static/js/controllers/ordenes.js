import { getProductosSelect } from '../services/producto.service.js';
import { getClientesSelect } from '../services/cliente.service.js';
import { createOrden, getOrdenes } from '../services/orden.service.js';
import { getDetallesByOrdenId, createDetalle } from '../services/detalle-orden.service.js';
import { sweetAlert, confirmAction, fillSelect } from '../utils/components.js';

let productosList = [];
let cartItems = [];

document.addEventListener('DOMContentLoaded', () => {
    initPOS();

    const btnProcesar = document.getElementById('btnProcesarOrden');
    if (btnProcesar) btnProcesar.addEventListener('click', procesarOrden);

    const btnHistorial = document.getElementById('btnVerHistorial');
    if (btnHistorial) btnHistorial.addEventListener('click', openHistorialModal);

    const closeHistorial = document.getElementById('closeHistorialBtn');
    if (closeHistorial) closeHistorial.addEventListener('click', () => {
        document.getElementById('historialModal').style.display = 'none';
    });

    const closeDetalle = document.getElementById('closeDetalleBtn');
    if (closeDetalle) closeDetalle.addEventListener('click', () => {
        document.getElementById('detalleModal').style.display = 'none';
    });
});

const initPOS = async () => {
    // Cargar clientes en el select
    await fillSelect('clientes/select', 'GET', 'clienteSelect');

    // Cargar productos en el grid
    const productosGrid = document.getElementById('productsGrid');
    try {
        const response = await getProductosSelect();

        if (!response.error) {
            productosList = response;
            renderProductos(productosList);
        } else {
            productosGrid.innerHTML = '<p style="color: red;">Error al cargar productos</p>';
        }
    } catch (error) {
        productosGrid.innerHTML = '<p style="color: red;">Error de red al cargar productos</p>';
    }
};

const renderProductos = (list) => {
    const grid = document.getElementById('productsGrid');
    grid.innerHTML = '';

    if (list.length === 0) {
        grid.innerHTML = '<p>No hay productos disponibles.</p>';
        return;
    }

    list.forEach(p => {
        const div = document.createElement('div');
        div.className = 'product-card-pos';
        div.innerHTML = `
            <div style="font-weight: 600; margin-bottom: 0.5rem; font-size: 0.9rem;">${p.nombre || 'Producto'}</div>
            <div style="color: var(--primary-color); font-weight: bold;">$${parseFloat(p.precio).toFixed(2)}</div>
        `;
        div.addEventListener('click', () => addToCart(p));
        grid.appendChild(div);
    });
};

const addToCart = (producto) => {
    const existingIndex = cartItems.findIndex(item => item.producto.id === producto.id);

    if (existingIndex > -1) {
        cartItems[existingIndex].cantidad += 1;
    } else {
        cartItems.push({
            producto: producto,
            cantidad: 1,
            precioUnitario: parseFloat(producto.precio)
        });
    }

    renderCart();
};

window.updateQty = (index, delta) => {
    cartItems[index].cantidad += delta;
    if (cartItems[index].cantidad <= 0) {
        cartItems.splice(index, 1);
    }
    renderCart();
};

const renderCart = () => {
    const cartContainer = document.getElementById('cartItems');
    const totalContainer = document.getElementById('cartTotal');

    cartContainer.innerHTML = '';
    let total = 0;

    cartItems.forEach((item, index) => {
        const subtotal = item.cantidad * item.precioUnitario;
        total += subtotal;

        const div = document.createElement('div');
        div.className = 'cart-item';
        div.innerHTML = `
            <div class="cart-item-info">
                <div style="font-weight: 500; font-size: 0.9rem;">${item.producto.nombre}</div>
                <div style="font-size: 0.8rem; color: var(--text-muted);">$${item.precioUnitario.toFixed(2)} c/u</div>
            </div>
            <div class="cart-item-actions">
                <button class="qty-btn" onclick="updateQty(${index}, -1)">-</button>
                <span>${item.cantidad}</span>
                <button class="qty-btn" onclick="updateQty(${index}, 1)">+</button>
            </div>
            <div style="font-weight: 600; width: 60px; text-align: right;">$${subtotal.toFixed(2)}</div>
        `;
        cartContainer.appendChild(div);
    });

    totalContainer.textContent = total.toFixed(2);
};

const procesarOrden = async () => {
    const clienteId = document.getElementById('clienteSelect').value;

    if (!clienteId) {
        sweetAlert(3, 'Debe seleccionar un cliente.');
        return;
    }

    if (cartItems.length === 0) {
        sweetAlert(3, 'El carrito está vacío.');
        return;
    }

    const confirm = await confirmAction('¿Desea procesar la orden?');
    if (!confirm) return;

    try {
        const btn = document.getElementById('btnProcesarOrden');
        btn.disabled = true;
        btn.textContent = 'Procesando...';

        // 1. Crear la Orden Base
        const totalAmount = cartItems.reduce((sum, item) => sum + (item.cantidad * item.precioUnitario), 0);

        const ordenPayload = {
            clienteId: clienteId,
            estado: 'PENDIENTE',
            total: totalAmount
        };

        const ordenResponse = await createOrden(ordenPayload);

        if (ordenResponse.error) {
            sweetAlert(2, ordenResponse.message || 'Error al crear la orden base.');
            return;
        }

        // Recuperar el ID de la orden creada
        const newOrden = ordenResponse.content || ordenResponse.data || ordenResponse;
        const ordenId = newOrden.id;

        // 2. Crear los Detalles
        let hasDetailErrors = false;

        for (const item of cartItems) {
            const detallePayload = {
                ordenId: ordenId,
                productoId: item.producto.id,
                cantidad: item.cantidad,
                precioUnitario: item.precioUnitario,
                subtotal: item.cantidad * item.precioUnitario
            };

            const detalleRes = await createDetalle(detallePayload);
            if (detalleRes.error) {
                console.error('Error al crear el detalle del producto:', item.producto.nombre, detalleRes);
                hasDetailErrors = true;
            }
        }

        if (hasDetailErrors) {
            sweetAlert(3, 'Orden creada, pero hubo problemas guardando algunos detalles.');
        } else {
            sweetAlert(1, 'Orden y detalles procesados exitosamente.');
            cartItems = [];
            document.getElementById('clienteSelect').value = '';
            renderCart();
        }

    } catch (error) {
        console.error(error);
        sweetAlert(2, 'Error de conexión.');
    } finally {
        const btn = document.getElementById('btnProcesarOrden');
        btn.disabled = false;
        btn.textContent = 'Procesar Orden';
    }
};

// Historial
const openHistorialModal = () => {
    document.getElementById('historialModal').style.display = 'block';
    loadHistorialOrdenes();
};

const loadHistorialOrdenes = async () => {
    const tbody = document.getElementById('ordenesTableBody');
    tbody.innerHTML = '<tr><td colspan="6" style="text-align: center;">Cargando...</td></tr>';

    try {
        const response = await getOrdenes();

        if (response.error) {
            tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; color: red;">Error al cargar</td></tr>`;
            return;
        }

        const content = response.content || response.data || response;
        tbody.innerHTML = '';

        if (Array.isArray(content) && content.length > 0) {
            content.forEach(orden => {
                let badge = '';
                switch (orden.estado) {
                    case 'PENDIENTE':
                        badge = '<span style="color: #f39c12; font-weight: bold;">Pendiente</span>'; break;
                    case 'ENTREGADO':
                        badge = '<span style="color: #27ae60; font-weight: bold;">Entregado</span>'; break;
                    case 'CANCELADO':
                        badge = '<span style="color: #c0392b; font-weight: bold;">Cancelado</span>'; break;
                    default:
                        badge = orden.estado;
                }

                const fecha = new Date(orden.fechaEmision).toLocaleString('es-ES');

                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>...${orden.id.substring(orden.id.length - 8)}</td>
                    <td>${orden.cliente?.nombre || 'N/A'}</td>
                    <td>${fecha}</td>
                    <td>${badge}</td>
                    <td>$${parseFloat(orden.total || 0).toFixed(2)}</td>
                    <td>
                        <button class="btn" style="background: transparent; border: 1px solid var(--primary-color); color: var(--primary-color)" onclick="window.verDetalle('${orden.id}')">Detalle</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = `<tr><td colspan="6" style="text-align: center;">No hay órdenes registradas.</td></tr>`;
        }
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; color: red;">Error general.</td></tr>`;
    }
};

window.verDetalle = async (ordenId) => {
    document.getElementById('detalleModal').style.display = 'block';
    const tbody = document.getElementById('detalleTableBody');
    tbody.innerHTML = '<tr><td colspan="4" style="text-align: center;">Cargando...</td></tr>';

    try {
        const response = await getDetallesByOrdenId(ordenId);

        if (response.error) {
            tbody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: red;">Error al cargar detalles</td></tr>`;
            return;
        }

        const content = response.content || response.data || response;
        tbody.innerHTML = '';

        if (Array.isArray(content) && content.length > 0) {
            content.forEach(detalle => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${detalle.producto?.nombre || 'Producto Desconocido'}</td>
                    <td>${detalle.cantidad}</td>
                    <td>$${parseFloat(detalle.precioUnitario || 0).toFixed(2)}</td>
                    <td>$${(detalle.cantidad * parseFloat(detalle.precioUnitario || 0)).toFixed(2)}</td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = `<tr><td colspan="4" style="text-align: center;">No hay detalles registrados.</td></tr>`;
        }
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: red;">Error general.</td></tr>`;
    }
};
