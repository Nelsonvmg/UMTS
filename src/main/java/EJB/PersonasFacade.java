package EJB;

import Entity.Personas;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

@Stateless
public class PersonasFacade extends AbstractFacade<Personas> implements PersonasFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public PersonasFacade() {
        super(Personas.class);
    }

    @Override
    public Personas findByNumeroDocumento(String numeroDocumento) {
        if (numeroDocumento == null || numeroDocumento.trim().isEmpty()) {
            return null;
        }
        TypedQuery<Personas> query = em.createQuery(
                "SELECT p FROM Personas p WHERE p.numeroDocumento = :doc",
                Personas.class);
        query.setParameter("doc", numeroDocumento.trim());
        List<Personas> lista = query.getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }
}
