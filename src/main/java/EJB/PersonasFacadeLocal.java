package EJB;

import Entity.Personas;
import java.util.List;
import javax.ejb.Local;

@Local
public interface PersonasFacadeLocal {

    void create(Personas personas);

    void edit(Personas personas);

    void remove(Personas personas);

    Personas find(Object id);

    List<Personas> findAll();

    Personas findByNumeroDocumento(String numeroDocumento);

    List<Personas> findRange(int[] range);

    int count();
}
