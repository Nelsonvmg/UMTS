
package EJB;

import Entity.Direcciones;
import java.util.List;
import javax.ejb.Local;

@Local
public interface DireccionesFacadeLocal {

    void create(Direcciones direcciones);

    void edit(Direcciones direcciones);

    void remove(Direcciones direcciones);

    Direcciones find(Object id);

    List<Direcciones> findAll();

    List<Direcciones> findRange(int[] range);

    int count();
    
}
