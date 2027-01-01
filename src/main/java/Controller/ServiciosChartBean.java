package Controller;

import EJB.ServiciosFacadeLocal;
import Entity.Servicios;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import org.primefaces.model.chart.Axis;
import org.primefaces.model.chart.AxisType;
import org.primefaces.model.chart.BarChartModel;
import org.primefaces.model.chart.ChartSeries;

@ManagedBean
@ViewScoped
public class ServiciosChartBean implements Serializable {
    @EJB
    private ServiciosFacadeLocal serviciosFacade;
    
    private static final Logger LOGGER = Logger.getLogger(ServiciosChartBean.class.getName());
    private BarChartModel serviciosModel;

    @PostConstruct
    public void init() {
        createBarModel();
    }

    private void createBarModel() {
        serviciosModel = new BarChartModel();
        configureChart();
        addSeriesToModel();
    }

    private void configureChart() {
        serviciosModel.setTitle("UM Technical Services");
        serviciosModel.setAnimate(true);
        serviciosModel.setLegendPosition("ne");
        serviciosModel.setShowPointLabels(true);
        serviciosModel.setDatatipFormat("%2$.2f"); // Tooltip format para dos decimales

        Axis xAxis = serviciosModel.getAxis(AxisType.X);
        xAxis.setLabel("Descripción de Servicio");
        xAxis.setTickAngle(-40); // Rotación de las etiquetas del eje X para mejorar la legibilidad

        Axis yAxis = serviciosModel.getAxis(AxisType.Y);
        yAxis.setLabel("Precio");
        yAxis.setMin(0);
        yAxis.setMax(findMaximumPrice() * 1.2); // Asumiendo que quieres un 20% más alto que el precio máximo
    }

    private void addSeriesToModel() {
        ChartSeries precioSeries = new ChartSeries();
        precioSeries.setLabel("Precio");

        try {
            List<Servicios> serviciosList = serviciosFacade.findAll();
            for (Servicios servicio : serviciosList) {
                precioSeries.set(servicio.getNombreServicio(), servicio.getPrecio());
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al recuperar datos de servicios: " + ex.getMessage(), ex);
            // Considera alguna forma de manejo de errores o notificación al usuario aquí.
        }

        serviciosModel.addSeries(precioSeries);
    }

    private double findMaximumPrice() {
        // Implementa la lógica para encontrar el precio máximo si es necesario.
        // Esto es útil si quieres establecer un máximo en el eje Y que no sea simplemente el valor predeterminado de PrimeFaces.
        return 100.0; // Este es un valor de ejemplo, deberías calcularlo basado en tus datos.
    }

    public BarChartModel getServiciosModel() {
        return serviciosModel;
    }
}
