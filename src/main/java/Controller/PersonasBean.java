package Controller;

import EJB.CorreosFacadeLocal;
import EJB.DireccionesFacadeLocal;
import EJB.PersonasFacadeLocal;
import EJB.UsuariosFacadeLocal;
import Entity.Correos;
import Entity.Direcciones;
import Entity.Personas;
import Entity.Usuarios;
import Entity.UsuariosRoles;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

@ViewScoped
@Named
public class PersonasBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(PersonasBean.class.getName());

    @EJB
    private PersonasFacadeLocal personasFacade;

    @EJB
    private CorreosFacadeLocal correosFacade;

    @EJB
    private DireccionesFacadeLocal direccionesFacade;

    @EJB
    private UsuariosFacadeLocal usuariosFacade;

    private List<Personas> personasList;
    private List<Personas> tecnicosList;
    private Map<Integer, String> rolesPorPersona;
    private Personas nuevaPersona;
    private Personas selectedPersona;
    private Direcciones nuevaDireccion;
    private String correoElectronico;
    private String nombreLugar;
    private String filtroBusqueda;
    private boolean soloRolTecnico;

    @PostConstruct
    public void init() {
        nuevaPersona = new Personas();
        nuevaDireccion = new Direcciones();
        nuevaPersona.setEstado(true);
        soloRolTecnico = false;
        cargarDatos();
    }

    public void cargarDatos() {
        rolesPorPersona = new HashMap<>();
        List<Usuarios> usuarios = usuariosFacade.findAllWithRelations();
        for (Usuarios u : usuarios) {
            if (u.getIdCliente() == null || u.getUsuariosRolesCollection() == null) {
                continue;
            }
            StringBuilder sb = new StringBuilder();
            for (UsuariosRoles ur : u.getUsuariosRolesCollection()) {
                if (ur.getIdRol() != null && ur.getIdRol().getNombreRol() != null) {
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    sb.append(ur.getIdRol().getNombreRol());
                }
            }
            if (sb.length() > 0) {
                rolesPorPersona.put(u.getIdCliente().getIdCliente(), sb.toString());
            }
        }

        List<Personas> todas = personasFacade.findAll();
        personasList = filtrarLista(todas, false);
        tecnicosList = filtrarLista(todas, soloRolTecnico);
    }

    private List<Personas> filtrarLista(List<Personas> origen, boolean filtrarTecnico) {
        String q = filtroBusqueda != null ? filtroBusqueda.trim().toLowerCase(Locale.ROOT) : "";
        List<Personas> resultado = new ArrayList<>();
        for (Personas p : origen) {
            String rol = obtenerRolPersona(p);
            if (filtrarTecnico && !rol.toLowerCase(Locale.ROOT).contains("tecnico")) {
                continue;
            }
            if (q.isEmpty()) {
                resultado.add(p);
                continue;
            }
            String idTxt = p.getIdCliente() != null ? String.valueOf(p.getIdCliente()) : "";
            String qNum = q.startsWith("#") ? q.substring(1) : q;
            String nom = p.getNombres() != null ? p.getNombres().toLowerCase(Locale.ROOT) : "";
            String ape = p.getApellidos() != null ? p.getApellidos().toLowerCase(Locale.ROOT) : "";
            String doc = p.getNumeroDocumento() != null ? p.getNumeroDocumento().toLowerCase(Locale.ROOT) : "";
            String tel = p.getNumeroTelefono() != null ? p.getNumeroTelefono().toLowerCase(Locale.ROOT) : "";
            if (idTxt.contains(qNum) || nom.contains(q) || ape.contains(q) || doc.contains(q) || tel.contains(q) || rol.toLowerCase(Locale.ROOT).contains(q)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public void buscarPersonas() {
        cargarDatos();
    }

    public void limpiarBusqueda() {
        filtroBusqueda = "";
        cargarDatos();
    }

    public String obtenerRolPersona(Personas p) {
        if (p == null || p.getIdCliente() == null || rolesPorPersona == null) {
            return "Sin usuario";
        }
        return rolesPorPersona.getOrDefault(p.getIdCliente(), "Sin usuario");
    }

    public String registrarPersona() {
        try {
            if (personasFacade.findByNumeroDocumento(nuevaPersona.getNumeroDocumento()) != null) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Documento duplicado", "Ya existe una persona registrada con ese número de documento.");
                return null;
            }
            personasFacade.create(nuevaPersona);

            if (correoElectronico != null && !correoElectronico.trim().isEmpty()) {
                Correos nuevoCorreo = new Correos();
                nuevoCorreo.setDireccionCorreo(correoElectronico.trim());
                nuevoCorreo.setIdCliente(nuevaPersona);
                correosFacade.create(nuevoCorreo);
            }

            if (nuevaDireccion.getDireccion() != null && !nuevaDireccion.getDireccion().trim().isEmpty()) {
                nuevaDireccion.setIdCliente(nuevaPersona);
                direccionesFacade.create(nuevaDireccion);
            }

            addMsg(FacesMessage.SEVERITY_INFO, "Registro exitoso", "La persona fue registrada correctamente.");
            reiniciarFormulario();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error registrando persona", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo guardar el registro: " + e.getMessage());
        }
        return null;
    }

    public void guardarCambios() {
        try {
            for (Personas persona : personasList) {
                personasFacade.edit(persona);
            }
            cargarDatos();
            addMsg(FacesMessage.SEVERITY_INFO, "Cambios guardados", "Los cambios en la ficha se guardaron correctamente.");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error guardando cambios", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron guardar los cambios.");
        }
    }

    public void prepararSubidaFoto(Personas persona) {
        this.selectedPersona = persona;
    }

    public void uploadFile(FileUploadEvent event) {
        try {
            UploadedFile uploadedFile = event.getFile();
            if (selectedPersona == null || uploadedFile == null || uploadedFile.getSize() == 0) {
                addMsg(FacesMessage.SEVERITY_WARN, "Atención", "Seleccione una persona y un archivo de imagen válido.");
                return;
            }

            String originalName = uploadedFile.getFileName() != null ? uploadedFile.getFileName().toLowerCase(Locale.ROOT) : "foto.png";
            String ext = ".png";
            if (originalName.endsWith(".jpg") || originalName.endsWith(".jpeg")) {
                ext = ".jpg";
            } else if (originalName.endsWith(".webp")) {
                ext = ".webp";
            } else if (originalName.endsWith(".gif")) {
                ext = ".gif";
            }

            Files.createDirectories(UploadsServlet.UPLOAD_DIR);
            String safeName = "persona_" + selectedPersona.getIdCliente() + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
            Path target = UploadsServlet.UPLOAD_DIR.resolve(safeName);
            try (InputStream in = uploadedFile.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

            String ctxPath = FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath();
            String publicUrl = ctxPath + "/uploads/" + safeName;
            selectedPersona.setFotoUrl(publicUrl);
            personasFacade.edit(selectedPersona);

            Object sessionObj = FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
            if (sessionObj instanceof Entity.Usuarios) {
                Entity.Usuarios sesionUs = (Entity.Usuarios) sessionObj;
                if (sesionUs.getIdCliente() != null
                        && selectedPersona.getIdCliente() != null
                        && selectedPersona.getIdCliente().equals(sesionUs.getIdCliente().getIdCliente())) {
                    sesionUs.getIdCliente().setFotoUrl(publicUrl);
                }
            }

            cargarDatos();

            addMsg(FacesMessage.SEVERITY_INFO, "Foto actualizada", "La fotografía de " + selectedPersona.getNombres() + " se subió correctamente.");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al cargar la foto", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error al cargar la foto", "No se pudo guardar la imagen: " + e.getMessage());
        }
    }

    public void iniciarSesionConGoogle() {
        String clientId = System.getenv().getOrDefault("GOOGLE_CLIENT_ID", "");
        if (clientId.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_WARN, "Google OAuth no configurado",
                    "Use 'Subir Foto' para cargar la imagen directamente al servidor o edite la URL de la fotografía.");
            return;
        }
        try {
            String redirectUri = System.getenv().getOrDefault("GOOGLE_REDIRECT_URI",
                    "http://localhost:8080/UMTS/faces/views/personas/ficha_tecnicos.xhtml");
            String urlAutorizacionGoogle = "https://accounts.google.com/o/oauth2/auth"
                    + "?client_id=" + clientId
                    + "&redirect_uri=" + redirectUri
                    + "&scope=https://www.googleapis.com/auth/photoslibrary"
                    + "&response_type=code";
            FacesContext.getCurrentInstance().getExternalContext().redirect(urlAutorizacionGoogle);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error al iniciar la sesión de Google", e);
        }
    }

    public void prepararEdicion(Personas persona) {
        this.selectedPersona = persona;
    }

    public void actualizarPersona() {
        try {
            if (selectedPersona == null || selectedPersona.getIdCliente() == null) {
                addMsg(FacesMessage.SEVERITY_WARN, "Atención", "No hay una persona seleccionada.");
                return;
            }
            if (selectedPersona.getNombres() != null) {
                selectedPersona.setNombres(selectedPersona.getNombres().trim());
            }
            if (selectedPersona.getApellidos() != null) {
                selectedPersona.setApellidos(selectedPersona.getApellidos().trim());
            }
            if (selectedPersona.getFotoUrl() != null && selectedPersona.getFotoUrl().trim().isEmpty()) {
                selectedPersona.setFotoUrl(null);
            }
            personasFacade.edit(selectedPersona);
            cargarDatos();
            addMsg(FacesMessage.SEVERITY_INFO, "Persona actualizada",
                    "Los datos de " + selectedPersona.getNombres() + " se actualizaron correctamente.");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error actualizando persona", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar la persona.");
        }
    }

    public void limpiarFormulario() {
        reiniciarFormulario();
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    private void reiniciarFormulario() {
        nuevaPersona = new Personas();
        nuevaPersona.setEstado(true);
        nuevaDireccion = new Direcciones();
        correoElectronico = "";
        cargarDatos();
    }

    private void addMsg(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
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

    public List<Personas> getTecnicosList() {
        return tecnicosList;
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

    public String getFiltroBusqueda() {
        return filtroBusqueda;
    }

    public void setFiltroBusqueda(String filtroBusqueda) {
        this.filtroBusqueda = filtroBusqueda;
    }

    public boolean isSoloRolTecnico() {
        return soloRolTecnico;
    }

    public void setSoloRolTecnico(boolean soloRolTecnico) {
        this.soloRolTecnico = soloRolTecnico;
    }
}
