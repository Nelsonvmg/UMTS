/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package EJB;

import Entity.FeedbackServicio;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

/**
 *
 * @author Usuario
 */
@Stateless
public class FeedbackServicioFacade extends AbstractFacade<FeedbackServicio> implements FeedbackServicioFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public FeedbackServicioFacade() {
        super(FeedbackServicio.class);
    }

    @Override
    public List<FeedbackServicio> findAllWithRelations() {
        TypedQuery<FeedbackServicio> query = em.createQuery(
                "SELECT DISTINCT f FROM FeedbackServicio f "
                + "LEFT JOIN FETCH f.idSolicitud s "
                + "LEFT JOIN FETCH s.idServicio "
                + "LEFT JOIN FETCH s.idCliente "
                + "ORDER BY f.fechaFeedback DESC, f.idFeedback DESC",
                FeedbackServicio.class);
        return query.getResultList();
    }

}
