
package EJB;

import Entity.Usuarios;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;


@Stateless
public class UsuariosFacade extends AbstractFacade<Usuarios> implements UsuariosFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public UsuariosFacade() {
        super(Usuarios.class);
    }
    @Override
    public Usuarios acceder(Usuarios us) {
        Usuarios usuario = null;
        String consulta = "";
        try {
            consulta = "SELECT DISTINCT u FROM Usuarios u LEFT JOIN FETCH u.usuariosRolesCollection ur LEFT JOIN FETCH ur.idRol WHERE u.username=?1 AND u.password=?2";
            Query query = em.createQuery(consulta);
            query.setParameter(1, us.getUsername());
            query.setParameter(2, us.getPassword());

            List<Usuarios> lista = query.getResultList();
            if (!lista.isEmpty()) {
                usuario = lista.get(0);
            }
        } catch (Exception e) {
            throw e;
        }
        return usuario;
    }    
}
