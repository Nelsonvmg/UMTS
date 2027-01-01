package Converter;

import Entity.Roles;
import EJB.RolesFacadeLocal;
import javax.ejb.EJB;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.application.FacesMessage;

public class RolConverter implements Converter {

    @EJB
    private RolesFacadeLocal rolesFacade;

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        try {
            if ("null".equals(value)) {
                return null; // Manejar explícitamente el valor nulo
            }

            // Mensaje de registro para verificar el valor de rolesFacade
            System.out.println("RolesFacade: " + rolesFacade);

            if (rolesFacade != null) {
                return rolesFacade.find(Long.valueOf(value));
            } else {
                throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de conversión", "El RolesFacade es nulo."));
            }
        } catch (NumberFormatException e) {
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de conversión", "No se puede convertir el valor " + value + " a un objeto Roles."));
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null || !(value instanceof Roles)) {
            return "null"; // Convertir explícitamente el valor nulo a cadena
        }

        return String.valueOf(((Roles) value).getIdRol());
    }
}
