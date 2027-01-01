package Controller;

import Entity.Personas;
import EJB.PersonasFacadeLocal;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Serializable;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import org.primefaces.model.file.UploadedFile;

@Named
@ViewScoped
public class ImportarController implements Serializable {

    @EJB
    private PersonasFacadeLocal personasFacade;

    private UploadedFile file;

    // Getters y setters
    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    public void importarCSV() {
        if (file != null && file.getSize() > 0) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
                String line;
                // Omitir la primera línea si es el encabezado del CSV
                reader.readLine();
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split(",");
                    Personas persona = new Personas();
                    persona.setNombres(data[0]);
                    persona.setApellidos(data[1]);
                    persona.setTipoDocumento(data[2]);
                    persona.setNumeroDocumento(data[3]);
                    persona.setTipoTelefono(data[4]);
                    persona.setNumeroTelefono(data[5]);
                    persona.setEstado(Boolean.valueOf(data[6]));
                    persona.setFotoUrl(data[7]);
                    // Antes de crear, puedes imprimir o registrar la entidad para verificar los datos
                    System.out.println(persona.toString()); // O utiliza un logger si está disponible
                    personasFacade.create(persona);
                }
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Importación exitosa", null));
            } catch (ConstraintViolationException e) {
                // Aquí capturas las violaciones de las restricciones de validación
                for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, violation.getMessage(), null));
                }
            } catch (Exception e) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al importar: " + e.getMessage(), null));
            }
        }
    }
}
