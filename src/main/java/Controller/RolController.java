package Controller;

import Entity.Roles;
import EJB.RolesFacadeLocal;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import org.primefaces.PrimeFaces;

@Named
@ViewScoped
public class RolController implements Serializable {

    @EJB
    private RolesFacadeLocal rolesFacade;

    private List<Roles> listaRoles;
    private List<Roles> listaRolesActivos; // Lista para roles activos
    private Roles rolSeleccionado;

    @PostConstruct
    public void init() {
        rolSeleccionado = new Roles();
        cargarTodosLosRoles(); // Carga todos los roles
        cargarRolesActivos(); // Carga solo roles activos
    }

    public void cargarTodosLosRoles() {
        listaRoles = rolesFacade.findAll();
    }

    public void cargarRolesActivos() {
        listaRolesActivos = rolesFacade.findAllActive();
    }

    public void prepararEdicion(Roles rol) {
        this.rolSeleccionado = rol;
    }

    public void guardarRol() {
        if (rolSeleccionado != null) {
            rolesFacade.edit(rolSeleccionado);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Rol actualizado con éxito", null));
            rolSeleccionado = new Roles();
            cargarTodosLosRoles(); // Recargar todos los roles
            cargarRolesActivos(); // Recargar roles activos
        }
    }

    public void prepararEliminacion(Roles rol) {
        setRolSeleccionado(rol);
    }

    public void eliminarRolLogicoConfirmado() {
        if (rolSeleccionado != null) {
            rolSeleccionado.setEstado(false);
            rolesFacade.edit(rolSeleccionado);
            cargarRolesActivos();

            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Rol Eliminado! ", null);
            PrimeFaces.current().dialog().showMessageDynamic(message);

            FacesContext.getCurrentInstance().getPartialViewContext().getRenderIds().add(":DeshabilitarRoles:rolesTable :DeshabilitarRoles:messages");

            // Restablece el rol seleccionado
            setRolSeleccionado(null);
        }
    }

    public void crearNuevoRol() {
        if (rolSeleccionado != null) {
            rolSeleccionado.setEstado(true); // Establece el estado como activo por defecto
            rolesFacade.create(rolSeleccionado);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Nuevo rol creado con éxito", null));
            rolSeleccionado = new Roles();
            cargarTodosLosRoles(); // Recargar todos los roles
            cargarRolesActivos(); // Recargar roles activos
        }
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    // Getters y setters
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
}
