/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package EJB;

import Entity.AsignacionesTecnicos;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 *
 * @author Usuario
 */
@Stateless
public class AsignacionesTecnicosFacade extends AbstractFacade<AsignacionesTecnicos> implements AsignacionesTecnicosFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AsignacionesTecnicosFacade() {
        super(AsignacionesTecnicos.class);
    }
    
}
