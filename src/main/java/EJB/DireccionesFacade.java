
package EJB;

import Entity.Direcciones;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Stateless
public class DireccionesFacade extends AbstractFacade<Direcciones> implements DireccionesFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public DireccionesFacade() {
        super(Direcciones.class);
    }
    
}
