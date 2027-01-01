package Controller;

import EJB.ServiciosFacadeLocal;
import Entity.Servicios;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

@Named
@ViewScoped
public class ServiciosController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private ServiciosFacadeLocal serviciosFacade;

    private List<Servicios> listaServicios;
    private Servicios servicioSeleccionado;
    private String filtroBusqueda;

    @PostConstruct
    public void init() {
        prepararNuevo();
        cargarServicios();
    }

    public void prepararNuevo() {
        servicioSeleccionado = new Servicios();
        servicioSeleccionado.setPrecio(BigDecimal.ZERO);
        servicioSeleccionado.setEstado("Activo");
    }

    public void cargarServicios() {
        List<Servicios> todos = serviciosFacade.findAll();
        if (filtroBusqueda == null || filtroBusqueda.trim().isEmpty()) {
            listaServicios = todos;
            return;
        }
        String q = filtroBusqueda.trim().toLowerCase(Locale.ROOT);
        String qNum = q.startsWith("#") ? q.substring(1) : q;
        List<Servicios> filtrados = new ArrayList<>();
        for (Servicios s : todos) {
            String idTxt = s.getIdServicio() != null ? String.valueOf(s.getIdServicio()) : "";
            String nombre = s.getNombreServicio() != null ? s.getNombreServicio().toLowerCase(Locale.ROOT) : "";
            String desc = s.getDescripcion() != null ? s.getDescripcion().toLowerCase(Locale.ROOT) : "";
            String est = s.getEstado() != null ? s.getEstado().toLowerCase(Locale.ROOT) : "activo";
            if (idTxt.contains(qNum) || nombre.contains(q) || desc.contains(q) || est.contains(q)) {
                filtrados.add(s);
            }
        }
        listaServicios = filtrados;
    }

    public void buscarServicios() {
        cargarServicios();
    }

    public void limpiarBusqueda() {
        filtroBusqueda = "";
        cargarServicios();
    }

    public void registrarServicio() {
        if (servicioSeleccionado == null) {
            return;
        }
        String nombre = servicioSeleccionado.getNombreServicio() != null
                ? servicioSeleccionado.getNombreServicio().trim() : "";
        if (nombre.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Campo obligatorio", "El nombre del servicio es obligatorio.");
            return;
        }
        if (servicioSeleccionado.getPrecio() == null) {
            servicioSeleccionado.setPrecio(BigDecimal.ZERO);
        }
        if (servicioSeleccionado.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Validación", "El precio no puede ser negativo.");
            return;
        }
        try {
            servicioSeleccionado.setNombreServicio(nombre);
            servicioSeleccionado.setEstado("Activo");
            serviciosFacade.create(servicioSeleccionado);
            addMsg(FacesMessage.SEVERITY_INFO, "Registrado", "Servicio '" + nombre + "' registrado correctamente.");
            prepararNuevo();
            cargarServicios();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo registrar el servicio: " + e.getMessage());
        }
    }

    public void prepararEdicion(Servicios servicio) {
        this.servicioSeleccionado = servicio;
    }

    public void actualizarServicio() {
        if (servicioSeleccionado == null || servicioSeleccionado.getIdServicio() == null) {
            return;
        }
        if (servicioSeleccionado.getPrecio() == null) {
            servicioSeleccionado.setPrecio(BigDecimal.ZERO);
        }
        if (servicioSeleccionado.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Validación", "El precio no puede ser negativo.");
            return;
        }
        try {
            serviciosFacade.edit(servicioSeleccionado);
            addMsg(FacesMessage.SEVERITY_INFO, "Actualizado", "Servicio actualizado correctamente.");
            cargarServicios();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el servicio: " + e.getMessage());
        }
    }

    public void prepararDeshabilitar(Servicios servicio) {
        this.servicioSeleccionado = servicio;
    }

    public void deshabilitarServicio() {
        if (servicioSeleccionado == null || servicioSeleccionado.getIdServicio() == null) {
            return;
        }
        try {
            servicioSeleccionado.setEstado("Inactivo");
            serviciosFacade.edit(servicioSeleccionado);
            addMsg(FacesMessage.SEVERITY_INFO, "Deshabilitado", "Servicio '" + servicioSeleccionado.getNombreServicio() + "' marcado como Inactivo.");
            prepararNuevo();
            cargarServicios();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo deshabilitar el servicio: " + e.getMessage());
        }
    }

    public void habilitarServicio(Servicios servicio) {
        if (servicio == null || servicio.getIdServicio() == null) {
            return;
        }
        try {
            servicio.setEstado("Activo");
            serviciosFacade.edit(servicio);
            addMsg(FacesMessage.SEVERITY_INFO, "Habilitado", "Servicio '" + servicio.getNombreServicio() + "' reactivado correctamente.");
            cargarServicios();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo reactivar el servicio: " + e.getMessage());
        }
    }

    public boolean esActivo(Servicios s) {
        return s != null && (s.getEstado() == null || "Activo".equalsIgnoreCase(s.getEstado()));
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    private void addMsg(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public List<Servicios> getListaServicios() {
        return listaServicios;
    }

    public Servicios getServicioSeleccionado() {
        return servicioSeleccionado;
    }

    public void setServicioSeleccionado(Servicios servicioSeleccionado) {
        this.servicioSeleccionado = servicioSeleccionado;
    }

    public String getFiltroBusqueda() {
        return filtroBusqueda;
    }

    public void setFiltroBusqueda(String filtroBusqueda) {
        this.filtroBusqueda = filtroBusqueda;
    }
}
