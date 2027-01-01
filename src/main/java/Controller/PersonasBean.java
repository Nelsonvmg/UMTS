package Controller;

import EJB.PersonasFacadeLocal;
import EJB.CorreosFacadeLocal;
import EJB.DireccionesFacadeLocal;
import Entity.Personas;
import Entity.Correos;
import Entity.Direcciones;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Named;
import javax.faces.view.ViewScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import Services.GooglePhotosService; // Asegúrate de importar tu servicio de Google Fotos
import java.io.IOException;
import javax.inject.Inject; // Asegúrate de añadir esta importación
import java.util.logging.Logger;
import java.util.logging.Level;

@ViewScoped
@Named
public class PersonasBean implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(PersonasBean.class.getName());

    @EJB
    private PersonasFacadeLocal personasFacade;

    @EJB
    private CorreosFacadeLocal correosFacade;

    @EJB
    private DireccionesFacadeLocal direccionesFacade;

    @Inject
    private GooglePhotosService googlePhotosService; // Inyecta el servicio de Google Fotos

    private List<Personas> personasList;
    private Personas nuevaPersona;
    private Personas selectedPersona; // Persona seleccionada para subir la foto
    private Direcciones nuevaDireccion;
    private String correoElectronico;
    private String nombreLugar;

    @PostConstruct
    public void init() {
        LOGGER.info("Initializing PersonasBean");
        nuevaPersona = new Personas();
        nuevaDireccion = new Direcciones();
        nuevaPersona.setEstado(true);
        personasList = personasFacade.findAll();

        // Dentro del método init()
        if (googlePhotosService == null) {
            googlePhotosService = new GooglePhotosService();
            LOGGER.info("GooglePhotosService initialized: " + (googlePhotosService != null));
        }
    }

    // Métodos para registrar y guardar cambios en Personas
    public String registrarPersona() {
        LOGGER.info("Registering new person");
        try {
            personasFacade.create(nuevaPersona);

            Correos nuevoCorreo = new Correos();
            nuevoCorreo.setDireccionCorreo(correoElectronico);
            nuevoCorreo.setIdCliente(nuevaPersona);
            correosFacade.create(nuevoCorreo);

            nuevaDireccion.setIdCliente(nuevaPersona);
            direccionesFacade.create(nuevaDireccion);

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Successful Registration", "The registration was successful."));
            reiniciarFormulario();
            LOGGER.info("Person registered successfully: " + nuevaPersona.getIdCliente());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error registering person", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Registration Not Saved", "The registration could not be saved."));
        }
        return null;
    }

    public void guardarCambios() {
        LOGGER.info("Saving changes to persons");
        try {
            for (Personas persona : personasList) {
                personasFacade.edit(persona);
            }
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Changes Saved", "The changes have been saved successfully."));
            LOGGER.info("Changes saved successfully");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving changes", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error Saving", "The changes could not be saved."));
        }
    }

    // Método para subir la foto a Google Fotos
    public void uploadFile(FileUploadEvent event) {
         LOGGER.info("Iniciando método para subir foto a Google Fotos");
        try {
            UploadedFile uploadedFile = event.getFile();

            if (selectedPersona != null && uploadedFile != null) {
                LOGGER.info("Archivo y selectedPersona no son null");

                String imageUrl = googlePhotosService.uploadImage(uploadedFile);
                LOGGER.info("URL de la imagen de Google Fotos: " + imageUrl);

                if (imageUrl != null && !imageUrl.isEmpty()) {
                    selectedPersona.setFotoUrl(imageUrl);
                    LOGGER.info("Configuración de la URL de la foto a selectedPersona");

                    personasFacade.edit(selectedPersona);
                    LOGGER.info("PersonasFacade editar ejecutado");

                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, "foto subida", "La foto se ha subido correctamente."));
                } else {
                    LOGGER.warning("URL de la imagen es null o vacía");
                }
            } else {
                LOGGER.warning("Archivo o selectedPersona es null");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al cargar la foto", e);
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al cargar la foto", "La foto no se pudo subir."));
        }
        LOGGER.info("Salida del método uploadFile");
    }

    public void iniciarSesionConGoogle() {
        LOGGER.info("Redirigir al usuario a la página de autorización de Google");
        try {
            // Configura los parámetros para el flujo de autorización de Google            
            String clientId = System.getenv().getOrDefault("GOOGLE_CLIENT_ID", "");
            LOGGER.info("String clientId");            
            String redirectUri = System.getenv().getOrDefault("GOOGLE_REDIRECT_URI", "http://localhost:8080/UMTS/faces/views/personas/ficha_tecnicos.xhtml");
            LOGGER.info("String redirectUri");
            String scope = "https://www.googleapis.com/auth/photoslibrary";
            LOGGER.info("String scope");
            String responseType = "code";
            LOGGER.info("String responseType");
            String urlAutorizacionGoogle = "https://accounts.google.com/o/oauth2/auth" +
                    "?client_id=" + clientId +
                    "&redirect_uri=" + redirectUri +
                    "&scope=" + scope +
                    "&response_type=" + responseType;
            LOGGER.info("String urlAutorizacionGoogle");

            // Agrega log para imprimir la URL de autorización de Google
            LOGGER.info("URL de autorización de Google:");

            // Redirige al usuario a la página de autorización de Google
            FacesContext.getCurrentInstance().getExternalContext().redirect(urlAutorizacionGoogle);
            LOGGER.info("Redirige al usuario a la página de autorización de Google");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error al iniciar la sesión de Google", e);
            // Manejar la excepción, por ejemplo, mostrar un mensaje de error al usuario
        }
    }

    // Métodos auxiliares y Getters/Setters
    private void reiniciarFormulario() {
        LOGGER.info("Resetting people form");
        nuevaPersona = new Personas();
        nuevaPersona.setEstado(true);
        nuevaDireccion = new Direcciones();
        correoElectronico = "";
        personasList = personasFacade.findAll();
    }

    public Personas getNuevaPersona() {
        return nuevaPersona;
    }

    public void setNuevaPersona(Personas nuevaPersona) {
        this.nuevaPersona = nuevaPersona;
    }

    public List<Personas> getPersonasList() {
        return personasList;
    }

    public void setPersonasList(List<Personas> personasList) {
        this.personasList = personasList;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public Direcciones getNuevaDireccion() {
        return nuevaDireccion;
    }

    public void setNuevaDireccion(Direcciones nuevaDireccion) {
        this.nuevaDireccion = nuevaDireccion;
    }

    public Personas getSelectedPersona() {
        return selectedPersona;
    }

    public void setSelectedPersona(Personas selectedPersona) {
        this.selectedPersona = selectedPersona;
    }

    public String getNombreLugar() {
        return nombreLugar;
    }

    public void setNombreLugar(String nombreLugar) {
        this.nombreLugar = nombreLugar;
    }
}
