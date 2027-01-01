/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package EJB;

import Entity.SolicitudesServicio;
import java.util.List;
import javax.ejb.Local;

/**
 *
 * @author Usuario
 */
@Local
public interface SolicitudesServicioFacadeLocal {

    void create(SolicitudesServicio solicitudesServicio);

    void edit(SolicitudesServicio solicitudesServicio);

    void remove(SolicitudesServicio solicitudesServicio);

    SolicitudesServicio find(Object id);

    List<SolicitudesServicio> findAll();

    List<SolicitudesServicio> findRange(int[] range);

    int count();

    List<SolicitudesServicio> findAllWithRelations();
    
}
