
package EJB;

import Entity.Roles;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery; //Agregado Nelson
import java.util.List; //Agregado Nelson

@Stateless
public class RolesFacade extends AbstractFacade<Roles> implements RolesFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public RolesFacade() {
        super(Roles.class);
    }
    
    // Método para encontrar todos los roles activos Agregado Nelson
    @Override
    public List<Roles> findAllActive() {
        TypedQuery<Roles> query = em.createQuery("SELECT r FROM Roles r WHERE r.estado = TRUE", Roles.class);
        return query.getResultList();
    }
}
    
