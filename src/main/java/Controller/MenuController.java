package Controller;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.Serializable;

@Named
@SessionScoped
public class MenuController implements Serializable {

    /**
     * Cierra la sesión actual invalidando la sesión HTTP
     * y redirige al usuario a la página de inicio.
     * 
     * @return La ruta de la página de inicio con la opción de redirección.
     */
   public String cerrarSesion() {
    try {
        // Obtener el contexto de Faces
        FacesContext context = FacesContext.getCurrentInstance();

        // Obtener el objeto de solicitud HTTP
        HttpServletRequest request = (HttpServletRequest) context.getExternalContext().getRequest();

        // Obtener la sesión HTTP
        HttpSession session = request.getSession(false);

        // Invalidar la sesión si existe
        if (session != null) {
            session.invalidate();
        }

        // Redirigir a la página de inicio
        return "/index?faces-redirect=true";
    } catch (Exception e) {
        // Manejar la excepción (puedes imprimir el stack trace o manejar de manera personalizada)
        e.printStackTrace();
        return "/index?faces-redirect=true"; // Otra acción en caso de error
    }
}
}
