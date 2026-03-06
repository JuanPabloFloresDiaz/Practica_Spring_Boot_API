import { getEstadisticasOrdenes } from '../services/orden.service.js';
import { sweetAlert } from '../utils/components.js';

document.addEventListener('DOMContentLoaded', async () => {
    try {
        const data = await getEstadisticasOrdenes();

        if (data && !data.error) {
            // Preparar datos para el gráfico
            const labels = Object.keys(data);
            const values = Object.values(data);

            const hasData = labels.length > 0;
            const chartLabels = hasData ? labels : ['Sin datos'];
            const chartValues = hasData ? values : [1];
            const chartColors = hasData ? [
                'var(--primary-color)',
                'var(--secondary-color)',
                'var(--accent-color)',
                '#e74c3c',
                '#3498db'
            ] : ['#e2e8f0'];

            const ctx = document.getElementById('ordenesChart').getContext('2d');
            new Chart(ctx, {
                type: 'pie',
                data: {
                    labels: chartLabels,
                    datasets: [{
                        label: 'Órdenes por Estado',
                        data: chartValues,
                        backgroundColor: chartColors,
                        borderWidth: 1
                    }]
                },
                options: {
                    responsive: true,
                    plugins: {
                        legend: {
                            position: 'bottom',
                            display: hasData
                        },
                        title: {
                            display: true,
                            text: hasData ? 'Distribución de Órdenes' : 'No hay órdenes aún'
                        },
                        tooltip: {
                            enabled: hasData
                        }
                    }
                }
            });
        }
    } catch (error) {
        console.error('Error al cargar estadísticas:', error);
        sweetAlert(2, 'No se pudieron cargar las estadísticas del dashboard.');
    }
});
