package Controller;

import EJB.FeedbackServicioFacadeLocal;
import EJB.RolesFacadeLocal;
import EJB.ServiciosFacadeLocal;
import EJB.SolicitudesServicioFacadeLocal;
import EJB.UsuariosFacadeLocal;
import Entity.FeedbackServicio;
import Entity.Roles;
import Entity.Servicios;
import Entity.SolicitudesServicio;
import Entity.Usuarios;
import Entity.UsuariosRoles;
import java.io.Serializable;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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
import org.primefaces.model.chart.PieChartModel;

@Named("serviciosChartBean")
@ViewScoped
public class ServiciosChartBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ServiciosChartBean.class.getName());

    @EJB
    private ServiciosFacadeLocal serviciosFacade;

    @EJB
    private SolicitudesServicioFacadeLocal solicitudesFacade;

    @EJB
    private FeedbackServicioFacadeLocal feedbackFacade;

    @EJB
    private UsuariosFacadeLocal usuariosFacade;

    @EJB
    private RolesFacadeLocal rolesFacade;

    private String tipoGrafica = "tarifas";
    private String tituloVista;
    private String subtituloVista;
    private String kpi1Label;
    private String kpi1Valor;
    private String kpi2Label;
    private String kpi2Valor;
    private String kpi3Label;
    private String kpi3Valor;

    private BarChartModel barModel;
    private PieChartModel pieModel;
    private boolean graficaBarras = true;

    @PostConstruct
    public void init() {
        cargarGraficaSeleccionada();
    }

    public void cargarGraficaSeleccionada() {
        String tipo = (tipoGrafica != null) ? tipoGrafica.trim().toLowerCase(Locale.ROOT) : "tarifas";
        switch (tipo) {
            case "demanda":
                tipoGrafica = "demanda";
                cargarDemandaPorServicio();
                break;
            case "estados":
                tipoGrafica = "estados";
                cargarEstadoOrdenes();
                break;
            case "calificaciones":
                tipoGrafica = "calificaciones";
                cargarCalificacionesPorServicio();
                break;
            case "usuarios":
                tipoGrafica = "usuarios";
                cargarUsuariosPorRol();
                break;
            case "tarifas":
            default:
                tipoGrafica = "tarifas";
                cargarTarifasPorServicio();
                break;
        }
    }

    private void cargarTarifasPorServicio() {
        graficaBarras = true;
        pieModel = null;
        tituloVista = "Tarifas por Servicio Técnico";
        subtituloVista = "Comparativa de precios base en pesos colombianos (COP) del catálogo activo.";

        barModel = new BarChartModel();
        barModel.setTitle("Tarifas por Servicio Técnico (COP)");
        barModel.setAnimate(false);
        barModel.setLegendPosition("ne");
        barModel.setShowPointLabels(true);
        barModel.setSeriesColors("06B6D4");
        barModel.setDatatipFormat("$ %2$.0f");

        ChartSeries series = new ChartSeries();
        series.setLabel("Precio Base (COP)");

        double maxPrice = 0.0;
        double sumPrice = 0.0;
        int totalServicios = 0;

        try {
            List<Servicios> servicios = serviciosFacade.findAll();
            if (servicios != null && !servicios.isEmpty()) {
                totalServicios = servicios.size();
                for (Servicios s : servicios) {
                    double precio = s.getPrecio() != null ? s.getPrecio().doubleValue() : 0.0;
                    series.set(s.getNombreServicio(), precio);
                    sumPrice += precio;
                    if (precio > maxPrice) {
                        maxPrice = precio;
                    }
                }
            } else {
                series.set("Sin servicios", 0);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al cargar tarifas de servicios", ex);
            series.set("Sin datos", 0);
        }

        barModel.addSeries(series);
        Axis xAxis = barModel.getAxis(AxisType.X);
        xAxis.setLabel("Servicio Técnico");
        xAxis.setTickAngle(-30);

        Axis yAxis = barModel.getAxis(AxisType.Y);
        yAxis.setLabel("Precio (COP)");
        yAxis.setMin(0);
        yAxis.setMax(Math.ceil((maxPrice > 0 ? maxPrice : 100000.0) * 1.2));

        double promedio = totalServicios > 0 ? sumPrice / totalServicios : 0.0;
        kpi1Label = "Servicios en Catálogo";
        kpi1Valor = String.valueOf(totalServicios);
        kpi2Label = "Tarifa Promedio";
        kpi2Valor = formatearCop(promedio);
        kpi3Label = "Tarifa Máxima";
        kpi3Valor = formatearCop(maxPrice);
    }

    private void cargarDemandaPorServicio() {
        graficaBarras = true;
        pieModel = null;
        tituloVista = "Demanda de Órdenes por Servicio";
        subtituloVista = "Volumen histórico de solicitudes técnicas registradas por cada tipo de servicio.";

        barModel = new BarChartModel();
        barModel.setTitle("Demanda de Órdenes por Servicio");
        barModel.setAnimate(false);
        barModel.setLegendPosition("ne");
        barModel.setShowPointLabels(true);
        barModel.setSeriesColors("2563EB");
        barModel.setDatatipFormat("%2$.0f orden(es)");

        Map<String, Integer> conteo = new LinkedHashMap<>();
        int totalOrdenes = 0;
        try {
            List<Servicios> servicios = serviciosFacade.findAll();
            if (servicios != null) {
                for (Servicios s : servicios) {
                    conteo.put(s.getNombreServicio(), 0);
                }
            }
            List<SolicitudesServicio> solicitudes = solicitudesFacade.findAllWithRelations();
            if (solicitudes != null) {
                totalOrdenes = solicitudes.size();
                for (SolicitudesServicio sol : solicitudes) {
                    if (sol.getIdServicio() != null && sol.getIdServicio().getNombreServicio() != null) {
                        String nom = sol.getIdServicio().getNombreServicio();
                        conteo.put(nom, conteo.getOrDefault(nom, 0) + 1);
                    }
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al cargar demanda de servicios", ex);
        }

        ChartSeries series = new ChartSeries();
        series.setLabel("Órdenes Registradas");
        int maxCount = 0;
        String topServicio = "N/A";
        if (conteo.isEmpty()) {
            series.set("Sin datos", 0);
        } else {
            for (Map.Entry<String, Integer> entry : conteo.entrySet()) {
                series.set(entry.getKey(), entry.getValue());
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                    topServicio = entry.getKey();
                }
            }
        }
        barModel.addSeries(series);

        Axis xAxis = barModel.getAxis(AxisType.X);
        xAxis.setLabel("Servicio Técnico");
        xAxis.setTickAngle(-30);

        Axis yAxis = barModel.getAxis(AxisType.Y);
        yAxis.setLabel("Cantidad de Órdenes");
        yAxis.setMin(0);
        yAxis.setMax(Math.max(5, maxCount + 2));

        kpi1Label = "Total Órdenes";
        kpi1Valor = String.valueOf(totalOrdenes);
        kpi2Label = "Más Solicitado";
        kpi2Valor = topServicio;
        kpi3Label = "Máx. por Servicio";
        kpi3Valor = maxCount + " orden(es)";
    }

    private void cargarEstadoOrdenes() {
        graficaBarras = false;
        barModel = null;
        tituloVista = "Estado de Órdenes de Servicio";
        subtituloVista = "Distribución operativa actual de las solicitudes según su estado de atención.";

        pieModel = new PieChartModel();
        pieModel.setTitle("Distribución de Órdenes por Estado");
        pieModel.setLegendPosition("e");
        pieModel.setShowDataLabels(true);
        pieModel.setShadow(false);
        pieModel.setSeriesColors("10B981,0284C7,F59E0B,64748B");

        Map<String, Integer> estados = new LinkedHashMap<>();
        int completadas = 0;
        int enProceso = 0;
        int agendadas = 0;
        int total = 0;

        try {
            List<SolicitudesServicio> solicitudes = solicitudesFacade.findAll();
            if (solicitudes != null) {
                total = solicitudes.size();
                for (SolicitudesServicio sol : solicitudes) {
                    String est = (sol.getEstado() != null && !sol.getEstado().trim().isEmpty())
                            ? sol.getEstado().trim() : "Sin estado";
                    estados.put(est, estados.getOrDefault(est, 0) + 1);
                    if ("Completado".equalsIgnoreCase(est)) {
                        completadas++;
                    } else if ("En Proceso".equalsIgnoreCase(est)) {
                        enProceso++;
                    } else if ("Agendado".equalsIgnoreCase(est)) {
                        agendadas++;
                    }
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al cargar estados de órdenes", ex);
        }

        if (estados.isEmpty()) {
            pieModel.set("Sin órdenes", 1);
        } else {
            for (Map.Entry<String, Integer> entry : estados.entrySet()) {
                pieModel.set(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue());
            }
        }

        kpi1Label = "Total Órdenes";
        kpi1Valor = String.valueOf(total);
        kpi2Label = "Completadas";
        kpi2Valor = String.valueOf(completadas);
        kpi3Label = "Pendientes / En Proceso";
        kpi3Valor = String.valueOf(agendadas + enProceso);
    }

    private void cargarCalificacionesPorServicio() {
        graficaBarras = true;
        pieModel = null;
        tituloVista = "Calificación Promedio por Servicio";
        subtituloVista = "Satisfacción de clientes (escala 1 a 5 estrellas) basada en el Maestro de Calificaciones.";

        barModel = new BarChartModel();
        barModel.setTitle("Calificación Promedio por Servicio (1 - 5 ★)");
        barModel.setAnimate(false);
        barModel.setLegendPosition("ne");
        barModel.setShowPointLabels(true);
        barModel.setSeriesColors("F59E0B");
        barModel.setDatatipFormat("%2$.1f ★");

        Map<String, double[]> acum = new LinkedHashMap<>();
        int totalCalif = 0;
        double sumaGlobal = 0.0;
        int cincoEstrellas = 0;

        try {
            List<FeedbackServicio> feedbacks = feedbackFacade.findAllWithRelations();
            if (feedbacks != null) {
                for (FeedbackServicio f : feedbacks) {
                    if (f.getCalificacion() == null) {
                        continue;
                    }
                    totalCalif++;
                    sumaGlobal += f.getCalificacion();
                    if (f.getCalificacion() >= 5) {
                        cincoEstrellas++;
                    }
                    String serv = (f.getIdSolicitud() != null
                            && f.getIdSolicitud().getIdServicio() != null
                            && f.getIdSolicitud().getIdServicio().getNombreServicio() != null)
                            ? f.getIdSolicitud().getIdServicio().getNombreServicio()
                            : "Otro Servicio";
                    double[] stats = acum.computeIfAbsent(serv, k -> new double[2]);
                    stats[0] += f.getCalificacion();
                    stats[1] += 1;
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al cargar calificaciones", ex);
        }

        ChartSeries series = new ChartSeries();
        series.setLabel("Promedio (Estrellas)");
        if (acum.isEmpty()) {
            series.set("Sin calificaciones", 0);
        } else {
            for (Map.Entry<String, double[]> entry : acum.entrySet()) {
                double avg = Math.round((entry.getValue()[0] / entry.getValue()[1]) * 10.0) / 10.0;
                series.set(entry.getKey(), avg);
            }
        }
        barModel.addSeries(series);

        Axis xAxis = barModel.getAxis(AxisType.X);
        xAxis.setLabel("Servicio Calificado");
        xAxis.setTickAngle(-25);

        Axis yAxis = barModel.getAxis(AxisType.Y);
        yAxis.setLabel("Calificación (1 a 5)");
        yAxis.setMin(0);
        yAxis.setMax(5.5);

        double promGlobal = totalCalif > 0 ? sumaGlobal / totalCalif : 0.0;
        kpi1Label = "Total Calificaciones";
        kpi1Valor = String.valueOf(totalCalif);
        kpi2Label = "Promedio General";
        kpi2Valor = String.format(Locale.US, "%.1f / 5.0 ★", promGlobal);
        kpi3Label = "Con 5 Estrellas";
        kpi3Valor = String.valueOf(cincoEstrellas);
    }

    private void cargarUsuariosPorRol() {
        graficaBarras = false;
        barModel = null;
        tituloVista = "Usuarios por Rol del Sistema";
        subtituloVista = "Distribución de cuentas registradas según su perfil de acceso en Configuración Central.";

        pieModel = new PieChartModel();
        pieModel.setTitle("Distribución de Usuarios por Rol");
        pieModel.setLegendPosition("e");
        pieModel.setShowDataLabels(true);
        pieModel.setShadow(false);
        pieModel.setSeriesColors("06B6D4,2563EB,8B5CF6,10B981,F59E0B");

        Map<String, Integer> porRol = new LinkedHashMap<>();
        int totalUsuarios = 0;
        int activos = 0;
        int totalRoles = 0;

        try {
            List<Roles> roles = rolesFacade.findAll();
            if (roles != null) {
                totalRoles = roles.size();
            }
            List<Usuarios> usuarios = usuariosFacade.findAllWithRelations();
            if (usuarios != null) {
                totalUsuarios = usuarios.size();
                for (Usuarios u : usuarios) {
                    if (Boolean.TRUE.equals(u.getEstado())) {
                        activos++;
                    }
                    String nombreRol = "Sin rol";
                    if (u.getUsuariosRolesCollection() != null && !u.getUsuariosRolesCollection().isEmpty()) {
                        UsuariosRoles ur = u.getUsuariosRolesCollection().iterator().next();
                        if (ur.getIdRol() != null && ur.getIdRol().getNombreRol() != null) {
                            nombreRol = ur.getIdRol().getNombreRol();
                        }
                    }
                    porRol.put(nombreRol, porRol.getOrDefault(nombreRol, 0) + 1);
                }
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al cargar usuarios por rol", ex);
        }

        if (porRol.isEmpty()) {
            pieModel.set("Sin usuarios", 1);
        } else {
            for (Map.Entry<String, Integer> entry : porRol.entrySet()) {
                pieModel.set(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue());
            }
        }

        kpi1Label = "Total Usuarios";
        kpi1Valor = String.valueOf(totalUsuarios);
        kpi2Label = "Usuarios Activos";
        kpi2Valor = String.valueOf(activos);
        kpi3Label = "Roles Configurados";
        kpi3Valor = String.valueOf(totalRoles);
    }

    private String formatearCop(double valor) {
        NumberFormat nf = NumberFormat.getIntegerInstance(new Locale("es", "CO"));
        return "$ " + nf.format(Math.round(valor));
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    public String getTipoGrafica() {
        return tipoGrafica;
    }

    public void setTipoGrafica(String tipoGrafica) {
        this.tipoGrafica = tipoGrafica;
    }

    public String getTituloVista() {
        return tituloVista;
    }

    public String getSubtituloVista() {
        return subtituloVista;
    }

    public String getKpi1Label() {
        return kpi1Label;
    }

    public String getKpi1Valor() {
        return kpi1Valor;
    }

    public String getKpi2Label() {
        return kpi2Label;
    }

    public String getKpi2Valor() {
        return kpi2Valor;
    }

    public String getKpi3Label() {
        return kpi3Label;
    }

    public String getKpi3Valor() {
        return kpi3Valor;
    }

    public BarChartModel getBarModel() {
        return barModel;
    }

    public PieChartModel getPieModel() {
        return pieModel;
    }

    public boolean isGraficaBarras() {
        return graficaBarras;
    }

    public boolean isGraficaTorta() {
        return !graficaBarras;
    }

    public int getActiveTabIndex() {
        if ("demanda".equals(tipoGrafica)) {
            return 1;
        }
        if ("estados".equals(tipoGrafica)) {
            return 2;
        }
        if ("calificaciones".equals(tipoGrafica)) {
            return 3;
        }
        if ("usuarios".equals(tipoGrafica)) {
            return 4;
        }
        return 0;
    }
}
