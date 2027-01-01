/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package EJB;

import Entity.FeedbackServicio;
import java.util.List;
import javax.ejb.Local;

/**
 *
 * @author Usuario
 */
@Local
public interface FeedbackServicioFacadeLocal {

    void create(FeedbackServicio feedbackServicio);

    void edit(FeedbackServicio feedbackServicio);

    void remove(FeedbackServicio feedbackServicio);

    FeedbackServicio find(Object id);

    List<FeedbackServicio> findAll();

    List<FeedbackServicio> findRange(int[] range);

    int count();

    List<FeedbackServicio> findAllWithRelations();
    
}
