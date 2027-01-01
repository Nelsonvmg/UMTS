/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Usuario
 */
@Entity
@Table(name = "asignaciones_tecnicos")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "AsignacionesTecnicos.findAll", query = "SELECT a FROM AsignacionesTecnicos a"),
    @NamedQuery(name = "AsignacionesTecnicos.findByIdAsignacion", query = "SELECT a FROM AsignacionesTecnicos a WHERE a.idAsignacion = :idAsignacion"),
    @NamedQuery(name = "AsignacionesTecnicos.findByFechaAsignacion", query = "SELECT a FROM AsignacionesTecnicos a WHERE a.fechaAsignacion = :fechaAsignacion")})
public class AsignacionesTecnicos implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_asignacion")
    private Integer idAsignacion;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_asignacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAsignacion;
    @Lob
    @Size(max = 65535)
    @Column(name = "observaciones")
    private String observaciones;
    @JoinColumn(name = "id_solicitud", referencedColumnName = "id_solicitud")
    @ManyToOne
    private SolicitudesServicio idSolicitud;
    @JoinColumn(name = "id_tecnico", referencedColumnName = "id_usuario")
    @ManyToOne
    private Usuarios idTecnico;

    public AsignacionesTecnicos() {
    }

    public AsignacionesTecnicos(Integer idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public AsignacionesTecnicos(Integer idAsignacion, Date fechaAsignacion) {
        this.idAsignacion = idAsignacion;
        this.fechaAsignacion = fechaAsignacion;
    }

    public Integer getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(Integer idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public Date getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(Date fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public SolicitudesServicio getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(SolicitudesServicio idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Usuarios getIdTecnico() {
        return idTecnico;
    }

    public void setIdTecnico(Usuarios idTecnico) {
        this.idTecnico = idTecnico;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idAsignacion != null ? idAsignacion.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AsignacionesTecnicos)) {
            return false;
        }
        AsignacionesTecnicos other = (AsignacionesTecnicos) object;
        if ((this.idAsignacion == null && other.idAsignacion != null) || (this.idAsignacion != null && !this.idAsignacion.equals(other.idAsignacion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entity.AsignacionesTecnicos[ idAsignacion=" + idAsignacion + " ]";
    }
    
}
