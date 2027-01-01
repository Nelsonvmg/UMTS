package Controller;

import Entity.Usuarios;
import EJB.UsuariosFacadeLocal;

import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

@Named
@ViewScoped
public class UsuariosController implements Serializable {

    @EJB
    private UsuariosFacadeLocal usuariosFacade;

    private List<Usuarios> listaUsuarios;
    private Usuarios usuarioSeleccionado;
    private String confirmarPassword;

    @PostConstruct
    public void init() {
        // Verificar instancia de EJB
        if (usuariosFacade == null) {
            System.out.println("Error: UsuariosFacade es nulo en UsuariosController");
        }

        cargarUsuarios();

        // Inicializar usuarioSeleccionado
        usuarioSeleccionado = new Usuarios();

        System.out.println("Método init de UsuariosController llamado");
    }

    public void cargarUsuarios() {
        listaUsuarios = usuariosFacade.findAll();
    }

    public void crearUsuario() {
        if (usuarioSeleccionado != null) {
            // Crear el usuario
            usuariosFacade.create(usuarioSeleccionado);

            // Limpiar los campos después de la creación
            usuarioSeleccionado = new Usuarios();
            confirmarPassword = null;

            // Recargar la lista después de la creación
            cargarUsuarios();

            // Mensaje de éxito
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Usuario creado exitosamente.");
            FacesContext.getCurrentInstance().addMessage(null, message);
        }
    }

    public void actualizarUsuario() {
        usuariosFacade.edit(usuarioSeleccionado);
        cargarUsuarios();
    }

    public void eliminarUsuario() {
        usuariosFacade.remove(usuarioSeleccionado);
        cargarUsuarios();
    }

    public String getConfirmarPassword() {
        return confirmarPassword;
    }

    public void setConfirmarPassword(String confirmarPassword) {
        this.confirmarPassword = confirmarPassword;
    }

    public List<Usuarios> getListaUsuarios() {
        return listaUsuarios;
    }

    public Usuarios getUsuarioSeleccionado() {
        return usuarioSeleccionado;
    }

    public void setUsuarioSeleccionado(Usuarios usuarioSeleccionado) {
        this.usuarioSeleccionado = usuarioSeleccionado;
    }
}
