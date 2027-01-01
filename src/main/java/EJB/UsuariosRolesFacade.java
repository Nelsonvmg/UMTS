
package EJB;

import Entity.UsuariosRoles;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Stateless
public class UsuariosRolesFacade extends AbstractFacade<UsuariosRoles> implements UsuariosRolesFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public UsuariosRolesFacade() {
        super(UsuariosRoles.class);
    }
    
}
