package EJB;

import Entity.UsuariosRoles;
import java.util.List;
import javax.ejb.Local;

@Local
public interface UsuariosRolesFacadeLocal {

    void create(UsuariosRoles usuariosRoles);

    void edit(UsuariosRoles usuariosRoles);

    void remove(UsuariosRoles usuariosRoles);

    UsuariosRoles find(Object id);

    List<UsuariosRoles> findAll();

    List<UsuariosRoles> findByUsuario(Integer idUsuario);

    void deleteByUsuario(Integer idUsuario);

    long countByRol(Integer idRol);

    List<UsuariosRoles> findRange(int[] range);

    int count();
}
