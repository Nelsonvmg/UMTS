
package EJB;

import Entity.Correos;
import java.util.List;
import javax.ejb.Local;

@Local
public interface CorreosFacadeLocal {

    void create(Correos correos);

    void edit(Correos correos);

    void remove(Correos correos);

    Correos find(Object id);

    List<Correos> findAll();

    List<Correos> findRange(int[] range);

    int count();
    
}
