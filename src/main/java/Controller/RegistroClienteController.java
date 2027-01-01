package Controller;

import EJB.CorreosFacadeLocal;
import EJB.DireccionesFacadeLocal;
import EJB.PersonasFacadeLocal;
import EJB.RolesFacadeLocal;
import EJB.UsuariosFacadeLocal;
import EJB.UsuariosRolesFacadeLocal;
import Entity.Correos;
import Entity.Direcciones;
import Entity.Personas;
import Entity.Roles;
import Entity.Usuarios;
import Entity.UsuariosRoles;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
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

    @EJB
    private PersonasFacadeLocal personasFacade;

    @EJB
    private CorreosFacadeLocal correosFacade;

    @EJB
    private DireccionesFacadeLocal direccionesFacade;

    @EJB
    private UsuariosFacadeLocal usuariosFacade;

    @EJB
    private RolesFacadeLocal rolesFacade;

    @EJB
    private UsuariosRolesFacadeLocal usuariosRolesFacade;

    private String nombres;
    private String apellidos;
    private String tipoDocumento;
    private String numeroDocumento;
    private String tipoTelefono;
    private String numeroTelefono;
    private String correoElectronico;

    private String localidad;
    private String barrio;
    private String direccion;
    private String tipoUbicacion;

    private String username;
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
        String tipoDocClean = trim(tipoDocumento);
        String numDocClean = trim(numeroDocumento);
        String tipoTelClean = trim(tipoTelefono);
        String numTelClean = trim(numeroTelefono);
        String emailClean = trim(correoElectronico).toLowerCase(Locale.ROOT);
        String usernameClean = trim(username);
        String pass = password != null ? password : "";
        String confirmPass = confirmarPassword != null ? confirmarPassword : "";

        if (nombresClean.isEmpty() || apellidosClean.isEmpty()
                || tipoDocClean.isEmpty() || numDocClean.isEmpty()
                || tipoTelClean.isEmpty() || numTelClean.isEmpty()
                || emailClean.isEmpty() || usernameClean.isEmpty()
                || pass.isEmpty() || confirmPass.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Campos obligatorios",
                    "Por favor completa todos los campos obligatorios del formulario.");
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

        if (usuariosFacade.findByUsername(usernameClean) != null) {
            addMsg(FacesMessage.SEVERITY_WARN, "Usuario no disponible",
                    "El nombre de usuario '" + usernameClean + "' ya está en uso. Por favor elige otro.");
            return null;
        }

        if (personasFacade.findByNumeroDocumento(numDocClean) != null) {
            addMsg(FacesMessage.SEVERITY_WARN, "Documento ya registrado",
                    "Ya existe una persona registrada con el documento '" + numDocClean + "'.");
            return null;
        }

        if (existeCorreo(emailClean)) {
            addMsg(FacesMessage.SEVERITY_WARN, "Correo ya registrado",
                    "El correo electrónico '" + emailClean + "' ya está asociado a otra cuenta.");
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
            persona.setTipoDocumento(tipoDocClean);
            persona.setNumeroDocumento(numDocClean);
            persona.setTipoTelefono(tipoTelClean);
            persona.setNumeroTelefono(numTelClean);
            persona.setEstado(true);
            personasFacade.create(persona);

            Correos correo = new Correos();
            correo.setDireccionCorreo(emailClean);
            correo.setIdCliente(persona);
            correosFacade.create(correo);

            String dirClean = trim(direccion);
            if (!dirClean.isEmpty()) {
                Direcciones dir = new Direcciones();
                dir.setIdCliente(persona);
                dir.setDireccion(dirClean);
                String ubicacionClean = trim(tipoUbicacion);
                dir.setTipoUbicacion(ubicacionClean.isEmpty() ? "Casa" : ubicacionClean);
                String locClean = trim(localidad);
                if (!locClean.isEmpty()) {
                    dir.setLocalidad(locClean);
                }
                String barrioClean = trim(barrio);
                if (!barrioClean.isEmpty()) {
                    dir.setBarrio(barrioClean);
                }
                dir.setCiudad("Bogotá");
                direccionesFacade.create(dir);
            }

            Usuarios usuario = new Usuarios();
            usuario.setUsername(usernameClean);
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

            this.usuarioRegistrado = usernameClean;
            this.nombreRegistrado = nombresClean + " " + apellidosClean;
            this.registroExitoso = true;
            this.password = null;
            this.confirmarPassword = null;

            addMsg(FacesMessage.SEVERITY_INFO, "Cuenta creada",
                    "Tu cuenta '" + usernameClean + "' fue registrada con rol Cliente. Ya puedes iniciar sesión.");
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
        this.tipoDocumento = null;
        this.numeroDocumento = null;
        this.tipoTelefono = null;
        this.numeroTelefono = null;
        this.correoElectronico = null;
        this.localidad = null;
        this.barrio = null;
        this.direccion = null;
        this.tipoUbicacion = null;
        this.username = null;
        this.password = null;
        this.confirmarPassword = null;
        this.registroExitoso = false;
        this.usuarioRegistrado = null;
        this.nombreRegistrado = null;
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

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getTipoTelefono() {
        return tipoTelefono;
    }

    public void setTipoTelefono(String tipoTelefono) {
        this.tipoTelefono = tipoTelefono;
    }

    public String getNumeroTelefono() {
        return numeroTelefono;
    }

    public void setNumeroTelefono(String numeroTelefono) {
        this.numeroTelefono = numeroTelefono;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTipoUbicacion() {
        return tipoUbicacion;
    }

    public void setTipoUbicacion(String tipoUbicacion) {
        this.tipoUbicacion = tipoUbicacion;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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
