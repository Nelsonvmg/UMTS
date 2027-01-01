/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package EJB;

import Entity.TokensRecuperacion;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 *
 * @author nelxo
 */
@Stateless
public class TokensRecuperacionFacade extends AbstractFacade<TokensRecuperacion> implements TokensRecuperacionFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public TokensRecuperacionFacade() {
        super(TokensRecuperacion.class);
    }
    
}
