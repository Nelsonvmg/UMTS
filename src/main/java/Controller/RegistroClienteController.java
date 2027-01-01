package Controller;

import EJB.CorreosFacadeLocal;
import EJB.PersonasFacadeLocal;
import EJB.RolesFacadeLocal;
import EJB.UsuariosFacadeLocal;
import EJB.UsuariosRolesFacadeLocal;
import Entity.Correos;
import Entity.Personas;
import Entity.Roles;
import Entity.Usuarios;
import Entity.UsuariosRoles;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

@Named("registroClienteController")
@ViewScoped
public class RegistroClienteController implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(RegistroClienteController.class.getName());
    private static final String ROL_CLIENTE = "Cliente";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,10}$");

    @EJB
    private PersonasFacadeLocal personasFacade;

    @EJB
    private CorreosFacadeLocal correosFacade;

    @EJB
    private UsuariosFacadeLocal usuariosFacade;

    @EJB
    private RolesFacadeLocal rolesFacade;

    @EJB
    private UsuariosRolesFacadeLocal usuariosRolesFacade;

    private String nombres;
    private String apellidos;
    private String correoElectronico;
    private String password;
    private String confirmarPassword;

    private boolean registroExitoso;
    private String usuarioRegistrado;
    private String nombreRegistrado;

    @PostConstruct
    public void init() {
        limpiarFormulario();
    }

    public String registrarCliente() {
        String nombresClean = trim(nombres);
        String apellidosClean = trim(apellidos);
        String emailClean = trim(correoElectronico).toLowerCase(Locale.ROOT);
        String pass = password != null ? password : "";
        String confirmPass = confirmarPassword != null ? confirmarPassword : "";

        if (nombresClean.isEmpty() || apellidosClean.isEmpty()
                || emailClean.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Campos obligatorios",
                    "Completa nombres, apellidos, correo, contraseña y su confirmación.");
            return null;
        }

        if (!EMAIL_PATTERN.matcher(emailClean).matches()) {
            addMsg(FacesMessage.SEVERITY_WARN, "Correo no válido",
                    "Ingresa una dirección de correo electrónico válida.");
            return null;
        }

        if (pass.length() < 4) {
            addMsg(FacesMessage.SEVERITY_WARN, "Contraseña muy corta",
                    "La contraseña debe tener al menos 4 caracteres.");
            this.password = null;
            this.confirmarPassword = null;
            return null;
        }

        if (!pass.equals(confirmPass)) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Contraseñas no coinciden",
                    "La contraseña y su confirmación deben ser iguales.");
            this.password = null;
            this.confirmarPassword = null;
            return null;
        }

        if (usuariosFacade.findByUsername(emailClean) != null || existeCorreo(emailClean)) {
            addMsg(FacesMessage.SEVERITY_WARN, "Correo ya registrado",
                    "El correo '" + emailClean + "' ya tiene una cuenta asociada. Inicia sesión o usa otro correo.");
            return null;
        }

        Roles rolCliente = obtenerRolCliente();
        if (rolCliente == null) {
            LOGGER.severe("No se encontró el rol 'Cliente' activo en la base de datos.");
            addMsg(FacesMessage.SEVERITY_ERROR, "Error de configuración",
                    "El rol Cliente no está disponible en el sistema. Contacta al administrador.");
            return null;
        }

        try {
            Personas persona = new Personas();
            persona.setNombres(nombresClean);
            persona.setApellidos(apellidosClean);
            persona.setTipoDocumento("C.C.");
            persona.setNumeroDocumento(generarDocumentoTemporal());
            persona.setEstado(true);
            personasFacade.create(persona);

            Correos correo = new Correos();
            correo.setDireccionCorreo(emailClean);
            correo.setIdCliente(persona);
            correosFacade.create(correo);

            Usuarios usuario = new Usuarios();
            usuario.setUsername(emailClean);
            usuario.setPassword(pass);
            usuario.setFechaUltimaConexion(new Date());
            usuario.setEstado(true);
            usuario.setIdCliente(persona);
            usuariosFacade.create(usuario);

            // El autorregistro asigna estrictamente el rol Cliente en servidor.
            UsuariosRoles usuarioRol = new UsuariosRoles();
            usuarioRol.setIdUsuario(usuario);
            usuarioRol.setIdRol(rolCliente);
            usuariosRolesFacade.create(usuarioRol);

            this.usuarioRegistrado = emailClean;
            this.nombreRegistrado = nombresClean + " " + apellidosClean;
            this.registroExitoso = true;
            this.password = null;
            this.confirmarPassword = null;

            addMsg(FacesMessage.SEVERITY_INFO, "Cuenta creada",
                    "Tu cuenta fue creada exitosamente. Inicia sesión con '" + emailClean + "'.");
            return null;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al registrar nuevo cliente", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Error en el registro",
                    "No se pudo completar el registro. Verifica tus datos e intenta nuevamente.");
            this.password = null;
            this.confirmarPassword = null;
            return null;
        }
    }

    public void limpiarFormulario() {
        this.nombres = null;
        this.apellidos = null;
        this.correoElectronico = null;
        this.password = null;
        this.confirmarPassword = null;
        this.registroExitoso = false;
        this.usuarioRegistrado = null;
        this.nombreRegistrado = null;
    }

    private String generarDocumentoTemporal() {
        for (int i = 0; i < 15; i++) {
            long num = ThreadLocalRandom.current().nextLong(9000000000L, 9999999999L);
            String candidate = "CLI-" + num;
            if (personasFacade.findByNumeroDocumento(candidate) == null) {
                return candidate;
            }
        }
        return "CLI-" + System.currentTimeMillis();
    }

    private Roles obtenerRolCliente() {
        List<Roles> roles = rolesFacade.findAll();
        if (roles == null) {
            return null;
        }
        for (Roles r : roles) {
            if (r != null && r.getNombreRol() != null
                    && ROL_CLIENTE.equalsIgnoreCase(r.getNombreRol().trim())
                    && !Boolean.FALSE.equals(r.getEstado())) {
                return r;
            }
        }
        return null;
    }

    private boolean existeCorreo(String emailLower) {
        List<Correos> correos = correosFacade.findAll();
        if (correos == null) {
            return false;
        }
        for (Correos c : correos) {
            if (c != null && c.getDireccionCorreo() != null
                    && emailLower.equalsIgnoreCase(c.getDireccionCorreo().trim())) {
                return true;
            }
        }
        return false;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void addMsg(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmarPassword() {
        return confirmarPassword;
    }

    public void setConfirmarPassword(String confirmarPassword) {
        this.confirmarPassword = confirmarPassword;
    }

    public boolean isRegistroExitoso() {
        return registroExitoso;
    }

    public String getUsuarioRegistrado() {
        return usuarioRegistrado;
    }

    public String getNombreRegistrado() {
        return nombreRegistrado;
    }
}
