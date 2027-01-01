package Controller;

import EJB.UsuariosFacadeLocal;
import Entity.Personas;
import Entity.Roles;
import Entity.Usuarios;
import Entity.UsuariosRoles;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;

import javax.faces.context.FacesContext;

import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@SessionScoped
public class ManagedUsuario implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(ManagedUsuario.class.getName());

    @EJB
    private UsuariosFacadeLocal usuarioFacade;
    private List<Usuarios> listaUsuario;

    private Personas persona;

    private Roles rol;

    private Usuarios usuario;

    public List<Usuarios> getListaUsuario() {
        this.listaUsuario = this.usuarioFacade.findAll();
        return listaUsuario;
    }

    public void setListaUsuario(List<Usuarios> listaUsuario) {
        this.listaUsuario = listaUsuario;
    }

    public Personas getPersona() {
        return persona;
    }

    public void setPersona(Personas persona) {
        this.persona = persona;
    }

    public Roles getRol() {
        return rol;
    }

    public void setTipo(Roles rol) {
        this.rol = rol;
    }

    public Usuarios getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuarios usuario) {
        this.usuario = usuario;
    }
    
    @PostConstruct
    public void init() {
        this.persona = new Personas();
        this.rol = new Roles();
        this.usuario = new Usuarios();
    }
    // ... otros campos y métodos

    public String validar() {
        FacesContext context = FacesContext.getCurrentInstance();

        try {
            Usuarios us = usuarioFacade.acceder(this.usuario);
            if (us != null) {
                Roles rolUsuario = obtenerRolDeUsuario(us);

                if (rolUsuario != null) {
                    String ruta = redireccionarPorRol(rolUsuario);
                    if (ruta != null) {
                        context.getExternalContext().getSessionMap().put("usuario", us);
                        this.usuario.setPassword("");
                        return ruta;
                    }
                    context.addMessage(null, new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Rol no reconocido",
                            "El rol asignado no tiene acceso configurado. Contacta al administrador."));
                    this.usuario.setPassword("");
                    return null;
                } else {
                    LOGGER.warning("El usuario no tiene roles asignados.");
                    context.addMessage(null, new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Sin rol asignado",
                            "Tu usuario no tiene un rol asignado. Contacta al administrador."));
                    this.usuario.setPassword("");
                    return null;
                }
            } else {
                Usuarios existente = usuarioFacade.findByUsername(this.usuario.getUsername());
                if (existente != null && Boolean.FALSE.equals(existente.getEstado())) {
                    LOGGER.warning("Intento de acceso de usuario deshabilitado: " + this.usuario.getUsername());
                    context.addMessage(null, new FacesMessage(
                            FacesMessage.SEVERITY_WARN,
                            "Cuenta deshabilitada",
                            "Este usuario está deshabilitado. Contacta al administrador."));
                } else {
                    LOGGER.warning("Credenciales incorrectas.");
                    context.addMessage(null, new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Credenciales incorrectas",
                            "El usuario o la contraseña son incorrectos. Verifica e intenta nuevamente."));
                }
                this.usuario.setPassword("");
                return null;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al validar el usuario", e);
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Error de inicio de sesión",
                    "Ocurrió un error inesperado al validar tus credenciales."));
            this.usuario.setPassword("");
            return null;
        }
    }

    private Roles obtenerRolDeUsuario(Usuarios usuario) {
        // Suponiendo que cada usuario tiene un solo rol, obtenemos el primer rol de la colección.
        Optional<UsuariosRoles> primerRol = usuario.getUsuariosRolesCollection().stream().findFirst();
        return primerRol.isPresent() ? primerRol.get().getIdRol() : null;
    }

    private String redireccionarPorRol(Roles rol) {
        LOGGER.info("Redireccionando por rol: " + rol.getNombreRol());
        switch (rol.getNombreRol()) {
            case "Administrador":
                return "/views/frontend/frontend_administrador.xhtml?faces-redirect=true";
            case "Cliente":
                return "/views/frontend/frontend_cliente.xhtml?faces-redirect=true";
            default:
                LOGGER.warning("Rol no reconocido: " + rol.getNombreRol());
                return null;
        }
    }

}
