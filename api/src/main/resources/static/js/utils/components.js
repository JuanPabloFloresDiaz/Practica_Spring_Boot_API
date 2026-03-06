import { fetchData } from './fetchData.js';

export const confirmAction = (message) => {
    return swal({
        title: 'Advertencia',
        text: message,
        icon: 'warning',
        closeOnClickOutside: false,
        closeOnEsc: false,
        buttons: {
            cancel: {
                text: 'No',
                value: false,
                visible: true
            },
            confirm: {
                text: 'Sí',
                value: true,
                visible: true
            }
        }
    });
};

export const confirmUpdateAction = (message) => {
    return swal({
        title: 'Aviso',
        text: message,
        icon: 'info',
        closeOnClickOutside: false,
        closeOnEsc: false,
        buttons: {
            cancel: {
                text: 'No',
                value: false,
                visible: true
            },
            confirm: {
                text: 'Sí',
                value: true,
                visible: true
            }
        }
    });
};

export const sweetAlert = async (type, text, timer, url = null) => {
    let title = '';
    let icon = '';
    switch (type) {
        case 1:
            title = 'Éxito';
            icon = 'success';
            break;
        case 2:
            title = 'Error';
            icon = 'error';
            break;
        case 3:
            title = 'Advertencia';
            icon = 'warning';
            break;
        case 4:
            title = 'Aviso';
            icon = 'info';
    }
    let options = {
        title: title,
        text: text,
        icon: icon,
        closeOnClickOutside: false,
        closeOnEsc: false,
        button: {
            text: 'Aceptar'
        }
    };
    (timer) ? options.timer = 3000 : options.timer = null;
    await swal(options);
    (url) ? location.href = url : undefined;
};

export const fillSelect = async (endpoint, action, select, selected = null) => {
    const DATA = await fetchData(endpoint, action);
    let content = '';

    if (!DATA.error && Array.isArray(DATA) && DATA.length > 0) {
        content += '<option value="" selected>Seleccione una opción</option>';
        DATA.forEach(row => {
            let value = Object.values(row)[0];
            let text = Object.values(row)[1];
            if (value != selected) {
                content += `<option value="${value}">${text}</option>`;
            } else {
                content += `<option value="${value}" selected>${text}</option>`;
            }
        });
    } else {
        content += '<option>No hay opciones disponibles</option>';
    }
    document.getElementById(select).innerHTML = content;
};
