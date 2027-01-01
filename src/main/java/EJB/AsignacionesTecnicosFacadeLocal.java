/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package EJB;

import Entity.AsignacionesTecnicos;
import java.util.List;
import javax.ejb.Local;

/**
 *
 * @author Usuario
 */
@Local
public interface AsignacionesTecnicosFacadeLocal {

    void create(AsignacionesTecnicos asignacionesTecnicos);

    void edit(AsignacionesTecnicos asignacionesTecnicos);

    void remove(AsignacionesTecnicos asignacionesTecnicos);

    AsignacionesTecnicos find(Object id);

    List<AsignacionesTecnicos> findAll();

    List<AsignacionesTecnicos> findRange(int[] range);

    int count();
    
}
