/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package EJB;

import Entity.SolicitudesServicio;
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
public class SolicitudesServicioFacade extends AbstractFacade<SolicitudesServicio> implements SolicitudesServicioFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public SolicitudesServicioFacade() {
        super(SolicitudesServicio.class);
    }

    @Override
    public List<SolicitudesServicio> findAllWithRelations() {
        TypedQuery<SolicitudesServicio> query = em.createQuery(
                "SELECT DISTINCT s FROM SolicitudesServicio s "
                + "LEFT JOIN FETCH s.idServicio "
                + "LEFT JOIN FETCH s.idCliente "
                + "ORDER BY s.idSolicitud DESC",
                SolicitudesServicio.class);
        return query.getResultList();
    }

}
