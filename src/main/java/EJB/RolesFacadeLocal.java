
package EJB;

import Entity.Roles;
import java.util.List;
import javax.ejb.Local;

@Local
public interface RolesFacadeLocal {

    void create(Roles roles);

    void edit(Roles roles);

    void remove(Roles roles);

    Roles find(Object id);

    List<Roles> findAll();
    
    List<Roles> findAllActive(); // Método agregado

    List<Roles> findRange(int[] range);

    int count();
    
}
