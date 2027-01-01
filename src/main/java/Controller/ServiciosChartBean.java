package Controller;

import EJB.ServiciosFacadeLocal;
import EJB.SolicitudesServicioFacadeLocal;
import Entity.Servicios;
import Entity.SolicitudesServicio;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import org.primefaces.model.chart.Axis;
import org.primefaces.model.chart.AxisType;
import org.primefaces.model.chart.BarChartModel;
import org.primefaces.model.chart.ChartSeries;

@Named("serviciosChartBean")
@ViewScoped
public class ServiciosChartBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ServiciosChartBean.class.getName());

    @EJB
    private ServiciosFacadeLocal serviciosFacade;

    @EJB
    private SolicitudesServicioFacadeLocal solicitudesFacade;

    private BarChartModel serviciosModel;
    private BarChartModel solicitudesModel;
    private List<Servicios> listaServicios;

    @PostConstruct
    public void init() {
        cargarModelos();
    }

    public void cargarModelos() {
        try {
            listaServicios = serviciosFacade.findAll();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al recuperar servicios: " + ex.getMessage(), ex);
        }
        createBarModel();
        createSolicitudesModel();
    }

    private void createBarModel() {
        serviciosModel = new BarChartModel();
        serviciosModel.setTitle("Tarifas por Servicio Técnico (COP)");
        serviciosModel.setAnimate(false);
        serviciosModel.setLegendPosition("ne");
        serviciosModel.setShowPointLabels(true);
        serviciosModel.setSeriesColors("06B6D4");
        serviciosModel.setDatatipFormat("$ %2$.0f");

        ChartSeries precioSeries = new ChartSeries();
        precioSeries.setLabel("Precio Base (COP)");

        double maxPrice = 0.0;
        if (listaServicios != null && !listaServicios.isEmpty()) {
            for (Servicios servicio : listaServicios) {
                double precio = servicio.getPrecio() != null ? servicio.getPrecio().doubleValue() : 0.0;
                precioSeries.set(servicio.getNombreServicio(), precio);
                if (precio > maxPrice) {
                    maxPrice = precio;
                }
            }
        } else {
            precioSeries.set("Sin servicios", 0);
        }
        serviciosModel.addSeries(precioSeries);

        Axis xAxis = serviciosModel.getAxis(AxisType.X);
        xAxis.setLabel("Servicio Técnico");
        xAxis.setTickAngle(-35);

        Axis yAxis = serviciosModel.getAxis(AxisType.Y);
        yAxis.setLabel("Precio (COP)");
        yAxis.setMin(0);
        yAxis.setMax(Math.ceil((maxPrice > 0 ? maxPrice : 100000.0) * 1.2));
    }

    private void createSolicitudesModel() {
        solicitudesModel = new BarChartModel();
        solicitudesModel.setTitle("Demanda de Órdenes por Servicio");
        solicitudesModel.setAnimate(false);
        solicitudesModel.setLegendPosition("ne");
        solicitudesModel.setShowPointLabels(true);
        solicitudesModel.setSeriesColors("2563EB");
        solicitudesModel.setDatatipFormat("%2$.0f orden(es)");

        Map<String, Integer> conteo = new LinkedHashMap<>();
        if (listaServicios != null) {
            for (Servicios s : listaServicios) {
                conteo.put(s.getNombreServicio(), 0);
            }
        }
        try {
            List<SolicitudesServicio> solicitudes = solicitudesFacade.findAll();
            for (SolicitudesServicio sol : solicitudes) {
                if (sol.getIdServicio() != null && sol.getIdServicio().getNombreServicio() != null) {
                    String nom = sol.getIdServicio().getNombreServicio();
                    conteo.put(nom, conteo.getOrDefault(nom, 0) + 1);
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al recuperar solicitudes: " + ex.getMessage(), ex);
        }

        ChartSeries demandas = new ChartSeries();
        demandas.setLabel("Solicitudes Registradas");
        int maxCount = 0;
        if (conteo.isEmpty()) {
            demandas.set("Sin datos", 0);
        } else {
            for (Map.Entry<String, Integer> entry : conteo.entrySet()) {
                demandas.set(entry.getKey(), entry.getValue());
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                }
            }
        }
        solicitudesModel.addSeries(demandas);

        Axis xAxis = solicitudesModel.getAxis(AxisType.X);
        xAxis.setLabel("Servicio Técnico");
        xAxis.setTickAngle(-35);

        Axis yAxis = solicitudesModel.getAxis(AxisType.Y);
        yAxis.setLabel("Cantidad de Órdenes");
        yAxis.setMin(0);
        yAxis.setMax(Math.max(5, maxCount + 2));
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    public BarChartModel getServiciosModel() {
        return serviciosModel;
    }

    public BarChartModel getSolicitudesModel() {
        return solicitudesModel;
    }

    public List<Servicios> getListaServicios() {
        return listaServicios;
    }
}
