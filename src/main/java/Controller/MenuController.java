package Controller;

import Entity.Personas;
import Entity.Usuarios;
import Entity.UsuariosRoles;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.Serializable;

@Named
@SessionScoped
public class MenuController implements Serializable {

    private static final long serialVersionUID = 1L;

    private Usuarios getUsuarioSesion() {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context == null) {
            return null;
        }
        return (Usuarios) context.getExternalContext().getSessionMap().get("usuario");
    }

    public String getRolUsuario() {
        Usuarios us = getUsuarioSesion();
        if (us != null && us.getUsuariosRolesCollection() != null) {
            for (UsuariosRoles ur : us.getUsuariosRolesCollection()) {
                if (ur.getIdRol() != null && ur.getIdRol().getNombreRol() != null) {
                    return ur.getIdRol().getNombreRol();
                }
            }
        }
        return "Usuario";
    }

    public String getNombreCompletoUsuario() {
        Usuarios us = getUsuarioSesion();
        if (us != null) {
            Personas p = us.getIdCliente();
            if (p != null) {
                String nombres = p.getNombres() != null ? p.getNombres().trim() : "";
                String apellidos = p.getApellidos() != null ? p.getApellidos().trim() : "";
                String completo = (nombres + " " + apellidos).trim();
                if (!completo.isEmpty()) {
                    return completo;
                }
            }
            if (us.getUsername() != null) {
                return us.getUsername();
            }
        }
        return "";
    }

    public String getDocumentoUsuario() {
        Usuarios us = getUsuarioSesion();
        if (us != null && us.getIdCliente() != null && us.getIdCliente().getNumeroDocumento() != null) {
            return us.getIdCliente().getNumeroDocumento().trim();
        }
        return "";
    }

    public String getFotoUsuario() {
        FacesContext context = FacesContext.getCurrentInstance();
        String ctxPath = "";
        if (context != null) {
            ExternalContext ec = context.getExternalContext();
            ctxPath = ec.getRequestContextPath() != null ? ec.getRequestContextPath() : "";
        }
        Usuarios us = getUsuarioSesion();
        if (us != null && us.getIdCliente() != null && us.getIdCliente().getFotoUrl() != null) {
            String url = us.getIdCliente().getFotoUrl().trim();
            if (!url.isEmpty()) {
                return url;
            }
        }
        return ctxPath + "/resources/images/default-avatar.svg";
    }

    /**
     * Cierra la sesión actual invalidando la sesión HTTP
     * y redirige al usuario a la página de inicio.
     * 
     * @return La ruta de la página de inicio con la opción de redirección.
     */
    public String cerrarSesion() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            HttpServletRequest request = (HttpServletRequest) context.getExternalContext().getRequest();
            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            return "/index?faces-redirect=true";
        } catch (Exception e) {
            e.printStackTrace();
            return "/index?faces-redirect=true";
        }
    }
}
