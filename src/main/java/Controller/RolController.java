package Controller;

import EJB.RolesFacadeLocal;
import EJB.UsuariosRolesFacadeLocal;
import Entity.Roles;
import java.io.Serializable;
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
public class RolController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private RolesFacadeLocal rolesFacade;

    @EJB
    private UsuariosRolesFacadeLocal usuariosRolesFacade;

    private List<Roles> listaRoles;
    private List<Roles> listaRolesActivos;
    private Roles rolSeleccionado;
    private String filtroBusqueda;

    @PostConstruct
    public void init() {
        rolSeleccionado = new Roles();
        cargarTodosLosRoles();
        cargarRolesActivos();
    }

    public void cargarTodosLosRoles() {
        List<Roles> todos = rolesFacade.findAll();
        listaRoles = aplicarFiltro(todos);
    }

    public void cargarRolesActivos() {
        List<Roles> activos = rolesFacade.findAllActive();
        listaRolesActivos = aplicarFiltro(activos);
    }

    private List<Roles> aplicarFiltro(List<Roles> origen) {
        if (filtroBusqueda == null || filtroBusqueda.trim().isEmpty()) {
            return origen;
        }
        String q = filtroBusqueda.trim().toLowerCase(Locale.ROOT);
        List<Roles> filtrados = new ArrayList<>();
        for (Roles r : origen) {
            String nombre = r.getNombreRol() != null ? r.getNombreRol().toLowerCase(Locale.ROOT) : "";
            String desc = r.getDescripcion() != null ? r.getDescripcion().toLowerCase(Locale.ROOT) : "";
            if (nombre.contains(q) || desc.contains(q)) {
                filtrados.add(r);
            }
        }
        return filtrados;
    }

    public void buscarRoles() {
        cargarTodosLosRoles();
        cargarRolesActivos();
    }

    public void limpiarBusqueda() {
        filtroBusqueda = "";
        cargarTodosLosRoles();
        cargarRolesActivos();
    }

    public void prepararEdicion(Roles rol) {
        this.rolSeleccionado = rol;
    }

    public void guardarRol() {
        if (rolSeleccionado != null) {
            rolesFacade.edit(rolSeleccionado);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Actualizado", "Rol actualizado con éxito."));
            rolSeleccionado = new Roles();
            cargarTodosLosRoles();
            cargarRolesActivos();
        }
    }

    public void prepararEliminacion(Roles rol) {
        setRolSeleccionado(rol);
    }

    public void eliminarRolLogicoConfirmado() {
        if (rolSeleccionado != null && rolSeleccionado.getIdRol() != null) {
            long asignados = usuariosRolesFacade.countByRol(rolSeleccionado.getIdRol());
            if (asignados > 0) {
                rolSeleccionado.setEstado(false);
                rolesFacade.edit(rolSeleccionado);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Rol deshabilitado",
                                "El rol tiene " + asignados + " usuario(s) asignado(s), por lo que se deshabilitó lógicamente."));
            } else {
                rolSeleccionado.setEstado(false);
                rolesFacade.edit(rolSeleccionado);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Rol deshabilitado", "El rol fue deshabilitado correctamente."));
            }
            rolSeleccionado = new Roles();
            cargarTodosLosRoles();
            cargarRolesActivos();
        }
    }

    public void reactivarRol(Roles rol) {
        if (rol != null && rol.getIdRol() != null) {
            rol.setEstado(true);
            rolesFacade.edit(rol);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Rol reactivado", "El rol '" + rol.getNombreRol() + "' está activo nuevamente."));
            cargarTodosLosRoles();
            cargarRolesActivos();
        }
    }

    public void crearNuevoRol() {
        if (rolSeleccionado != null) {
            rolSeleccionado.setEstado(true);
            rolesFacade.create(rolSeleccionado);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Registrado", "Nuevo rol creado con éxito."));
            rolSeleccionado = new Roles();
            cargarTodosLosRoles();
            cargarRolesActivos();
        }
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    public List<Roles> getListaRoles() {
        return listaRoles;
    }

    public void setListaRoles(List<Roles> listaRoles) {
        this.listaRoles = listaRoles;
    }

    public List<Roles> getListaRolesActivos() {
        return listaRolesActivos;
    }

    public void setListaRolesActivos(List<Roles> listaRolesActivos) {
        this.listaRolesActivos = listaRolesActivos;
    }

    public Roles getRolSeleccionado() {
        return rolSeleccionado;
    }

    public void setRolSeleccionado(Roles rolSeleccionado) {
        this.rolSeleccionado = rolSeleccionado;
    }

    public String getFiltroBusqueda() {
        return filtroBusqueda;
    }

    public void setFiltroBusqueda(String filtroBusqueda) {
        this.filtroBusqueda = filtroBusqueda;
    }
}
