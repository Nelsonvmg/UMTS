package Controller;

import EJB.FeedbackServicioFacadeLocal;
import EJB.SolicitudesServicioFacadeLocal;
import Entity.FeedbackServicio;
import Entity.Personas;
import Entity.Servicios;
import Entity.SolicitudesServicio;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

@Named("calificacionesController")
@ViewScoped
public class CalificacionesController implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(CalificacionesController.class.getName());

    @EJB
    private FeedbackServicioFacadeLocal feedbackFacade;

    @EJB
    private SolicitudesServicioFacadeLocal solicitudesFacade;

    private List<FeedbackServicio> listaCalificaciones;
    private List<FeedbackServicio> todasLasCalificaciones;
    private List<SolicitudesServicio> listaSolicitudes;

    private FeedbackServicio calificacionNueva;
    private Integer idSolicitudSeleccionada;

    private FeedbackServicio calificacionSeleccionada;
    private Integer idSolicitudEdicion;

    private String filtroBusqueda;

    @PostConstruct
    public void init() {
        resetNueva();
        cargarDatos();
    }

    private void resetNueva() {
        calificacionNueva = new FeedbackServicio();
        calificacionNueva.setCalificacion(5);
        idSolicitudSeleccionada = null;
    }

    public void cargarDatos() {
        try {
            todasLasCalificaciones = feedbackFacade.findAllWithRelations();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al cargar calificaciones", e);
            todasLasCalificaciones = new ArrayList<>();
        }
        try {
            listaSolicitudes = solicitudesFacade.findAllWithRelations();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al cargar solicitudes de servicio", e);
            listaSolicitudes = new ArrayList<>();
        }
        aplicarFiltro();
    }

    public void buscarCalificaciones() {
        aplicarFiltro();
    }

    public void limpiarBusqueda() {
        filtroBusqueda = "";
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        if (todasLasCalificaciones == null) {
            listaCalificaciones = new ArrayList<>();
            return;
        }
        if (filtroBusqueda == null || filtroBusqueda.trim().isEmpty()) {
            listaCalificaciones = new ArrayList<>(todasLasCalificaciones);
            return;
        }
        String q = filtroBusqueda.trim().toLowerCase(Locale.ROOT);
        String qNum = q.startsWith("#") ? q.substring(1) : q;
        List<FeedbackServicio> filtrados = new ArrayList<>();
        for (FeedbackServicio f : todasLasCalificaciones) {
            String idTxt = f.getIdFeedback() != null ? String.valueOf(f.getIdFeedback()) : "";
            String servicio = obtenerNombreServicio(f).toLowerCase(Locale.ROOT);
            String cliente = obtenerNombreCliente(f).toLowerCase(Locale.ROOT);
            String comentario = f.getComentario() != null ? f.getComentario().toLowerCase(Locale.ROOT) : "";
            String calif = f.getCalificacion() != null ? String.valueOf(f.getCalificacion()) : "";
            String solId = (f.getIdSolicitud() != null && f.getIdSolicitud().getIdSolicitud() != null)
                    ? String.valueOf(f.getIdSolicitud().getIdSolicitud()) : "";
            if (idTxt.contains(qNum) || servicio.contains(q) || cliente.contains(q) || comentario.contains(q)
                    || calif.equals(qNum) || solId.contains(qNum)) {
                filtrados.add(f);
            }
        }
        listaCalificaciones = filtrados;
    }

    public void registrarCalificacion() {
        try {
            if (idSolicitudSeleccionada == null) {
                addMsg(FacesMessage.SEVERITY_WARN, "Validación", "Debe seleccionar una orden de servicio.");
                return;
            }
            if (calificacionNueva.getCalificacion() == null
                    || calificacionNueva.getCalificacion() < 1
                    || calificacionNueva.getCalificacion() > 5) {
                addMsg(FacesMessage.SEVERITY_WARN, "Validación", "La calificación debe estar entre 1 y 5 estrellas.");
                return;
            }
            SolicitudesServicio solicitud = solicitudesFacade.find(idSolicitudSeleccionada);
            if (solicitud == null) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Error", "La solicitud seleccionada no existe.");
                return;
            }

            FeedbackServicio nueva = new FeedbackServicio();
            nueva.setIdSolicitud(solicitud);
            nueva.setCalificacion(calificacionNueva.getCalificacion());
            nueva.setComentario(calificacionNueva.getComentario() != null ? calificacionNueva.getComentario().trim() : "");
            nueva.setFechaFeedback(new Date());

            feedbackFacade.create(nueva);
            addMsg(FacesMessage.SEVERITY_INFO, "Calificación registrada",
                    "Se registró la calificación de " + nueva.getCalificacion() + " estrella(s) correctamente.");
            resetNueva();
            cargarDatos();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al registrar calificación", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo registrar la calificación.");
        }
    }

    public void prepararEdicion(FeedbackServicio f) {
        if (f == null) {
            return;
        }
        this.calificacionSeleccionada = f;
        this.idSolicitudEdicion = (f.getIdSolicitud() != null) ? f.getIdSolicitud().getIdSolicitud() : null;
    }

    public void actualizarCalificacion() {
        try {
            if (calificacionSeleccionada == null || calificacionSeleccionada.getIdFeedback() == null) {
                addMsg(FacesMessage.SEVERITY_WARN, "Atención", "No hay calificación seleccionada.");
                return;
            }
            if (calificacionSeleccionada.getCalificacion() == null
                    || calificacionSeleccionada.getCalificacion() < 1
                    || calificacionSeleccionada.getCalificacion() > 5) {
                addMsg(FacesMessage.SEVERITY_WARN, "Validación", "La calificación debe estar entre 1 y 5 estrellas.");
                return;
            }

            FeedbackServicio managed = feedbackFacade.find(calificacionSeleccionada.getIdFeedback());
            if (managed == null) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Error", "La calificación ya no existe.");
                return;
            }

            if (idSolicitudEdicion != null) {
                SolicitudesServicio sol = solicitudesFacade.find(idSolicitudEdicion);
                if (sol != null) {
                    managed.setIdSolicitud(sol);
                }
            }
            managed.setCalificacion(calificacionSeleccionada.getCalificacion());
            managed.setComentario(calificacionSeleccionada.getComentario() != null
                    ? calificacionSeleccionada.getComentario().trim() : "");
            if (managed.getFechaFeedback() == null) {
                managed.setFechaFeedback(new Date());
            }

            feedbackFacade.edit(managed);
            addMsg(FacesMessage.SEVERITY_INFO, "Calificación actualizada",
                    "La calificación #" + managed.getIdFeedback() + " fue actualizada.");
            cargarDatos();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar calificación", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar la calificación.");
        }
    }

    public void prepararEliminacion(FeedbackServicio f) {
        this.calificacionSeleccionada = f;
    }

    public void eliminarCalificacion() {
        try {
            if (calificacionSeleccionada == null || calificacionSeleccionada.getIdFeedback() == null) {
                addMsg(FacesMessage.SEVERITY_WARN, "Atención", "Seleccione una calificación para eliminar.");
                return;
            }
            FeedbackServicio managed = feedbackFacade.find(calificacionSeleccionada.getIdFeedback());
            if (managed != null) {
                feedbackFacade.remove(managed);
                addMsg(FacesMessage.SEVERITY_INFO, "Calificación eliminada",
                        "Se eliminó la calificación #" + managed.getIdFeedback() + ".");
            }
            calificacionSeleccionada = null;
            cargarDatos();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al eliminar calificación", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo eliminar la calificación.");
        }
    }

    public String obtenerNombreServicio(FeedbackServicio f) {
        if (f != null && f.getIdSolicitud() != null && f.getIdSolicitud().getIdServicio() != null
                && f.getIdSolicitud().getIdServicio().getNombreServicio() != null) {
            return f.getIdSolicitud().getIdServicio().getNombreServicio();
        }
        return "Sin servicio";
    }

    public String obtenerNombreCliente(FeedbackServicio f) {
        if (f != null && f.getIdSolicitud() != null && f.getIdSolicitud().getIdCliente() != null) {
            Personas p = f.getIdSolicitud().getIdCliente();
            String nom = ((p.getNombres() != null ? p.getNombres() : "") + " "
                    + (p.getApellidos() != null ? p.getApellidos() : "")).trim();
            if (!nom.isEmpty()) {
                return nom;
            }
        }
        return "Sin cliente";
    }

    public String obtenerEtiquetaSolicitud(SolicitudesServicio s) {
        if (s == null) {
            return "";
        }
        Servicios serv = s.getIdServicio();
        Personas cli = s.getIdCliente();
        String nombreServ = (serv != null && serv.getNombreServicio() != null) ? serv.getNombreServicio() : "Servicio";
        String nombreCli = (cli != null)
                ? ((cli.getNombres() != null ? cli.getNombres() : "") + " "
                + (cli.getApellidos() != null ? cli.getApellidos() : "")).trim()
                : "Cliente";
        String est = s.getEstado() != null ? s.getEstado() : "";
        return "Orden #" + s.getIdSolicitud() + " — " + nombreServ + " (" + nombreCli + (est.isEmpty() ? "" : " · " + est) + ")";
    }

    public int getTotalCalificaciones() {
        return listaCalificaciones != null ? listaCalificaciones.size() : 0;
    }

    public String getPromedioCalificacion() {
        if (listaCalificaciones == null || listaCalificaciones.isEmpty()) {
            return "0.0";
        }
        double suma = 0;
        int count = 0;
        for (FeedbackServicio f : listaCalificaciones) {
            if (f.getCalificacion() != null) {
                suma += f.getCalificacion();
                count++;
            }
        }
        if (count == 0) {
            return "0.0";
        }
        return String.format(Locale.US, "%.1f", suma / count);
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    private void addMsg(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public List<FeedbackServicio> getListaCalificaciones() {
        return listaCalificaciones;
    }

    public List<SolicitudesServicio> getListaSolicitudes() {
        return listaSolicitudes;
    }

    public FeedbackServicio getCalificacionNueva() {
        return calificacionNueva;
    }

    public void setCalificacionNueva(FeedbackServicio calificacionNueva) {
        this.calificacionNueva = calificacionNueva;
    }

    public Integer getIdSolicitudSeleccionada() {
        return idSolicitudSeleccionada;
    }

    public void setIdSolicitudSeleccionada(Integer idSolicitudSeleccionada) {
        this.idSolicitudSeleccionada = idSolicitudSeleccionada;
    }

    public FeedbackServicio getCalificacionSeleccionada() {
        return calificacionSeleccionada;
    }

    public void setCalificacionSeleccionada(FeedbackServicio calificacionSeleccionada) {
        this.calificacionSeleccionada = calificacionSeleccionada;
    }

    public Integer getIdSolicitudEdicion() {
        return idSolicitudEdicion;
    }

    public void setIdSolicitudEdicion(Integer idSolicitudEdicion) {
        this.idSolicitudEdicion = idSolicitudEdicion;
    }

    public String getFiltroBusqueda() {
        return filtroBusqueda;
    }

    public void setFiltroBusqueda(String filtroBusqueda) {
        this.filtroBusqueda = filtroBusqueda;
    }
}
