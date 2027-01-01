/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package EJB;

import Entity.TokensRecuperacion;
import java.util.List;
import javax.ejb.Local;

/**
 *
 * @author nelxo
 */
@Local
public interface TokensRecuperacionFacadeLocal {

    void create(TokensRecuperacion tokensRecuperacion);

    void edit(TokensRecuperacion tokensRecuperacion);

    void remove(TokensRecuperacion tokensRecuperacion);

    TokensRecuperacion find(Object id);

    List<TokensRecuperacion> findAll();

    List<TokensRecuperacion> findRange(int[] range);

    int count();
    
}
