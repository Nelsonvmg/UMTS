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
        Usuarios us;
        String ruta = "";

        try {
            us = usuarioFacade.acceder(this.usuario);
            if (us != null) {
                FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("usuario", us);

                Roles rolUsuario = obtenerRolDeUsuario(us);

                if (rolUsuario != null) {
                    // Aquí asignas la ruta basada en el rol del usuario
                    ruta = redireccionarPorRol(rolUsuario);
                } else {
                    LOGGER.warning("El usuario no tiene roles asignados.");
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Sin rol", "El usuario no tiene un rol asignado."));
                    ruta = "/views/login/login.xhtml?faces-redirect=true";
                }
            } else {
                LOGGER.warning("Credenciales incorrectas.");
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Usuario no Registrado", "Credenciales incorrectas"));
                ruta = "/views/login/login.xhtml?faces-redirect=true";
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al validar el usuario", e);
            FacesContext context = FacesContext.getCurrentInstance();
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de inicio de sesión", "Ocurrió un error inesperado."));
            ruta = "/views/login/login.xhtml?faces-redirect=true";
        }

        return ruta;
    }

    private Roles obtenerRolDeUsuario(Usuarios usuario) {
        // Suponiendo que cada usuario tiene un solo rol, obtenemos el primer rol de la colección.
        Optional<UsuariosRoles> primerRol = usuario.getUsuariosRolesCollection().stream().findFirst();
        return primerRol.isPresent() ? primerRol.get().getIdRol() : null;
    }

    private String redireccionarPorRol(Roles rol) {
        LOGGER.info("Redireccionando por rol: " + rol.getNombreRol());
        // Aquí tu lógica para redirigir en función del rol del usuario
        switch (rol.getNombreRol()) {
            case "Administrador":
                return "/views/frontend/frontend_administrador.xhtml?faces-redirect=true";
            case "Cliente":
                return "/views/frontend/frontend_cliente.xhtml?faces-redirect=true";
            // Agrega más casos según los roles que tengas
            default:
                LOGGER.warning("Rol no reconocido: " + rol.getNombreRol());
                return "/views/login/login.xhtml?faces-redirect=true";
        }
    }

}
