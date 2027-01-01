package Controller;

import Entity.Usuarios;
import Entity.UsuariosRoles;
import java.io.Serializable;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

@Named
@ViewScoped
public class PlantillaController implements Serializable {

    private static final long serialVersionUID = 1L;

    public void verificarSesion() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            ExternalContext ec = context.getExternalContext();
            Usuarios us = (Usuarios) ec.getSessionMap().get("usuario");
            if (us == null) {
                ec.redirect(ec.getRequestContextPath() + "/faces/views/login/login.xhtml");
            }
        } catch (Exception e) {
            // Ignored if response already committed
        }
    }

    public void verificarSesionAdmin() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            ExternalContext ec = context.getExternalContext();
            Usuarios us = (Usuarios) ec.getSessionMap().get("usuario");
            if (us == null) {
                ec.redirect(ec.getRequestContextPath() + "/faces/views/login/login.xhtml");
                return;
            }
            boolean isAdmin = false;
            if (us.getUsuariosRolesCollection() != null) {
                for (UsuariosRoles ur : us.getUsuariosRolesCollection()) {
                    if (ur.getIdRol() != null && "Administrador".equalsIgnoreCase(ur.getIdRol().getNombreRol())) {
                        isAdmin = true;
                        break;
                    }
                }
            }
            if (!isAdmin) {
                ec.redirect(ec.getRequestContextPath() + "/faces/views/frontend/frontend_cliente.xhtml");
            }
        } catch (Exception e) {
            // Ignored if response already committed
        }
    }
}
