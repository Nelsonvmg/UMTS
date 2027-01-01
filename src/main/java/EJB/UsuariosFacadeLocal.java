package EJB;

import Entity.Usuarios;
import java.util.List;
import javax.ejb.Local;

@Local
public interface UsuariosFacadeLocal {

    void create(Usuarios usuarios);

    void edit(Usuarios usuarios);

    void remove(Usuarios usuarios);

    Usuarios find(Object id);

    List<Usuarios> findAll();

    List<Usuarios> findAllWithRelations();

    Usuarios findByUsername(String username);

    List<Usuarios> findRange(int[] range);

    int count();

    Usuarios acceder(Usuarios us);
}
