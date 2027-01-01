package Controller;

import EJB.PersonasFacadeLocal;
import EJB.RolesFacadeLocal;
import EJB.UsuariosFacadeLocal;
import EJB.UsuariosRolesFacadeLocal;
import Entity.Personas;
import Entity.Roles;
import Entity.Usuarios;
import Entity.UsuariosRoles;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

@Named
@ViewScoped
public class UsuariosController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UsuariosFacadeLocal usuariosFacade;

    @EJB
    private RolesFacadeLocal rolesFacade;

    @EJB
    private PersonasFacadeLocal personasFacade;

    @EJB
    private UsuariosRolesFacadeLocal usuariosRolesFacade;

    private List<Usuarios> listaUsuarios;
    private List<Roles> listaRolesDisponibles;
    private List<Personas> listaPersonasDisponibles;

    private Usuarios usuarioSeleccionado;
    private String confirmarPassword;
    private String nuevoPassword;
    private Integer idRolSeleccionado;
    private Integer idPersonaSeleccionada;
    private String filtroBusqueda;

    @PostConstruct
    public void init() {
        cargarCatalogos();
        cargarUsuarios();
        prepararNuevo();
    }

    public void cargarCatalogos() {
        listaRolesDisponibles = rolesFacade.findAllActive();
        listaPersonasDisponibles = personasFacade.findAll();
    }

    public void cargarUsuarios() {
        List<Usuarios> todos = usuariosFacade.findAllWithRelations();
        if (filtroBusqueda == null || filtroBusqueda.trim().isEmpty()) {
            listaUsuarios = todos;
            return;
        }
        String q = filtroBusqueda.trim().toLowerCase(Locale.ROOT);
        String qNum = q.startsWith("#") ? q.substring(1) : q;
        List<Usuarios> filtrados = new ArrayList<>();
        for (Usuarios u : todos) {
            String idTxt = u.getIdUsuario() != null ? String.valueOf(u.getIdUsuario()) : "";
            String uname = u.getUsername() != null ? u.getUsername().toLowerCase(Locale.ROOT) : "";
            String persona = obtenerNombrePersona(u).toLowerCase(Locale.ROOT);
            String doc = (u.getIdCliente() != null && u.getIdCliente().getNumeroDocumento() != null)
                    ? u.getIdCliente().getNumeroDocumento().toLowerCase(Locale.ROOT) : "";
            String rol = obtenerNombreRol(u).toLowerCase(Locale.ROOT);
            String estadoTxt = Boolean.TRUE.equals(u.getEstado()) ? "activo" : "inactivo";
            if (idTxt.equals(qNum) || idTxt.contains(qNum)
                    || uname.contains(q) || persona.contains(q)
                    || doc.contains(q) || rol.contains(q) || estadoTxt.contains(q)) {
                filtrados.add(u);
            }
        }
        listaUsuarios = filtrados;
    }

    public void buscarUsuarios() {
        cargarUsuarios();
    }

    public void limpiarBusqueda() {
        filtroBusqueda = "";
        cargarUsuarios();
    }

    public void prepararNuevo() {
        usuarioSeleccionado = new Usuarios();
        usuarioSeleccionado.setEstado(true);
        confirmarPassword = null;
        nuevoPassword = null;
        idRolSeleccionado = null;
        idPersonaSeleccionada = null;
    }

    public void crearUsuario() {
        if (usuarioSeleccionado == null) {
            return;
        }
        String username = usuarioSeleccionado.getUsername() != null ? usuarioSeleccionado.getUsername().trim() : "";
        String password = usuarioSeleccionado.getPassword() != null ? usuarioSeleccionado.getPassword() : "";

        if (username.isEmpty() || password.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Campos obligatorios", "Debe ingresar nombre de usuario y contraseña.");
            return;
        }
        if (confirmarPassword == null || !password.equals(confirmarPassword)) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Validación", "Las contraseñas no coinciden.");
            return;
        }
        if (idRolSeleccionado == null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Rol requerido", "Debe seleccionar un rol para el usuario.");
            return;
        }
        if (usuariosFacade.findByUsername(username) != null) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Usuario duplicado", "Ya existe un usuario con el nombre '" + username + "'.");
            return;
        }

        try {
            usuarioSeleccionado.setUsername(username);
            usuarioSeleccionado.setFechaUltimaConexion(new Date());
            usuarioSeleccionado.setEstado(true);
            if (idPersonaSeleccionada != null) {
                usuarioSeleccionado.setIdCliente(personasFacade.find(idPersonaSeleccionada));
            }
            usuariosFacade.create(usuarioSeleccionado);

            Roles rol = rolesFacade.find(idRolSeleccionado);
            if (rol != null) {
                UsuariosRoles ur = new UsuariosRoles();
                ur.setIdUsuario(usuarioSeleccionado);
                ur.setIdRol(rol);
                usuariosRolesFacade.create(ur);
            }

            prepararNuevo();
            cargarUsuarios();
            addMsg(FacesMessage.SEVERITY_INFO, "Éxito", "Usuario creado y rol asignado correctamente.");
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo crear el usuario: " + e.getMessage());
        }
    }

    public void prepararEdicion(Usuarios usuario) {
        if (usuario == null) {
            return;
        }
        this.usuarioSeleccionado = usuario;
        this.nuevoPassword = "";
        this.confirmarPassword = "";
        this.idPersonaSeleccionada = usuario.getIdCliente() != null ? usuario.getIdCliente().getIdCliente() : null;
        this.idRolSeleccionado = null;
        List<UsuariosRoles> roles = usuariosRolesFacade.findByUsuario(usuario.getIdUsuario());
        if (!roles.isEmpty() && roles.get(0).getIdRol() != null) {
            this.idRolSeleccionado = roles.get(0).getIdRol().getIdRol();
        }
    }

    public void actualizarUsuario() {
        if (usuarioSeleccionado == null || usuarioSeleccionado.getIdUsuario() == null) {
            return;
        }
        String username = usuarioSeleccionado.getUsername() != null ? usuarioSeleccionado.getUsername().trim() : "";
        if (username.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Validación", "El nombre de usuario es obligatorio.");
            return;
        }
        Usuarios existente = usuariosFacade.findByUsername(username);
        if (existente != null && !existente.getIdUsuario().equals(usuarioSeleccionado.getIdUsuario())) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Usuario duplicado", "El nombre de usuario ya está en uso.");
            return;
        }
        if (nuevoPassword != null && !nuevoPassword.trim().isEmpty()) {
            if (!nuevoPassword.equals(confirmarPassword)) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Validación", "La nueva contraseña y su confirmación no coinciden.");
                return;
            }
            usuarioSeleccionado.setPassword(nuevoPassword);
        }

        try {
            usuarioSeleccionado.setUsername(username);
            usuarioSeleccionado.setIdCliente(
                    idPersonaSeleccionada != null ? personasFacade.find(idPersonaSeleccionada) : null);
            usuariosFacade.edit(usuarioSeleccionado);

            if (idRolSeleccionado != null) {
                usuariosRolesFacade.deleteByUsuario(usuarioSeleccionado.getIdUsuario());
                Roles rol = rolesFacade.find(idRolSeleccionado);
                if (rol != null) {
                    UsuariosRoles ur = new UsuariosRoles();
                    ur.setIdUsuario(usuarioSeleccionado);
                    ur.setIdRol(rol);
                    usuariosRolesFacade.create(ur);
                }
            }

            cargarUsuarios();
            nuevoPassword = "";
            confirmarPassword = "";
            addMsg(FacesMessage.SEVERITY_INFO, "Actualizado", "Usuario actualizado correctamente.");
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el usuario: " + e.getMessage());
        }
    }

    public void prepararDeshabilitar(Usuarios usuario) {
        this.usuarioSeleccionado = usuario;
    }

    public void deshabilitarUsuario() {
        if (usuarioSeleccionado == null || usuarioSeleccionado.getIdUsuario() == null) {
            return;
        }
        Usuarios actual = (Usuarios) FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("usuario");
        if (actual != null && actual.getIdUsuario().equals(usuarioSeleccionado.getIdUsuario())) {
            addMsg(FacesMessage.SEVERITY_WARN, "Acción bloqueada", "No puede deshabilitar su propia cuenta en sesión.");
            return;
        }
        try {
            usuarioSeleccionado.setEstado(false);
            usuariosFacade.edit(usuarioSeleccionado);
            cargarUsuarios();
            addMsg(FacesMessage.SEVERITY_INFO, "Deshabilitado", "Usuario '" + usuarioSeleccionado.getUsername() + "' deshabilitado correctamente.");
            prepararNuevo();
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo deshabilitar el usuario: " + e.getMessage());
        }
    }

    public void habilitarUsuario(Usuarios usuario) {
        if (usuario == null || usuario.getIdUsuario() == null) {
            return;
        }
        try {
            usuario.setEstado(true);
            usuariosFacade.edit(usuario);
            cargarUsuarios();
            addMsg(FacesMessage.SEVERITY_INFO, "Habilitado", "Usuario '" + usuario.getUsername() + "' reactivado correctamente.");
        } catch (Exception e) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo habilitar el usuario: " + e.getMessage());
        }
    }

    public void eliminarUsuario() {
        deshabilitarUsuario();
    }

    public String obtenerNombreRol(Usuarios u) {
        if (u == null || u.getUsuariosRolesCollection() == null || u.getUsuariosRolesCollection().isEmpty()) {
            return "Sin rol";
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
        return sb.length() > 0 ? sb.toString() : "Sin rol";
    }

    public String obtenerNombrePersona(Usuarios u) {
        if (u == null || u.getIdCliente() == null) {
            return "Sin asociar";
        }
        Personas p = u.getIdCliente();
        return ((p.getNombres() != null ? p.getNombres().trim() : "") + " "
                + (p.getApellidos() != null ? p.getApellidos().trim() : "")).trim();
    }

    public String cerrarVista() {
        return "/views/frontend/frontend_administrador?faces-redirect=true";
    }

    private void addMsg(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public List<Usuarios> getListaUsuarios() {
        return listaUsuarios;
    }

    public List<Roles> getListaRolesDisponibles() {
        return listaRolesDisponibles;
    }

    public List<Personas> getListaPersonasDisponibles() {
        return listaPersonasDisponibles;
    }

    public Usuarios getUsuarioSeleccionado() {
        return usuarioSeleccionado;
    }

    public void setUsuarioSeleccionado(Usuarios usuarioSeleccionado) {
        this.usuarioSeleccionado = usuarioSeleccionado;
    }

    public String getConfirmarPassword() {
        return confirmarPassword;
    }

    public void setConfirmarPassword(String confirmarPassword) {
        this.confirmarPassword = confirmarPassword;
    }

    public String getNuevoPassword() {
        return nuevoPassword;
    }

    public void setNuevoPassword(String nuevoPassword) {
        this.nuevoPassword = nuevoPassword;
    }

    public Integer getIdRolSeleccionado() {
        return idRolSeleccionado;
    }

    public void setIdRolSeleccionado(Integer idRolSeleccionado) {
        this.idRolSeleccionado = idRolSeleccionado;
    }

    public Integer getIdPersonaSeleccionada() {
        return idPersonaSeleccionada;
    }

    public void setIdPersonaSeleccionada(Integer idPersonaSeleccionada) {
        this.idPersonaSeleccionada = idPersonaSeleccionada;
    }

    public String getFiltroBusqueda() {
        return filtroBusqueda;
    }

    public void setFiltroBusqueda(String filtroBusqueda) {
        this.filtroBusqueda = filtroBusqueda;
    }
}
