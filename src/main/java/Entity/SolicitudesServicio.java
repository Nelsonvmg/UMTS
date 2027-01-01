/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

import java.io.Serializable;
import java.util.Collection;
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
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 *
 * @author Usuario
 */
@Entity
@Table(name = "solicitudes_servicio")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SolicitudesServicio.findAll", query = "SELECT s FROM SolicitudesServicio s"),
    @NamedQuery(name = "SolicitudesServicio.findByIdSolicitud", query = "SELECT s FROM SolicitudesServicio s WHERE s.idSolicitud = :idSolicitud"),
    @NamedQuery(name = "SolicitudesServicio.findByFechaSolicitud", query = "SELECT s FROM SolicitudesServicio s WHERE s.fechaSolicitud = :fechaSolicitud"),
    @NamedQuery(name = "SolicitudesServicio.findByFechaProgramada", query = "SELECT s FROM SolicitudesServicio s WHERE s.fechaProgramada = :fechaProgramada"),
    @NamedQuery(name = "SolicitudesServicio.findByFechaCompletado", query = "SELECT s FROM SolicitudesServicio s WHERE s.fechaCompletado = :fechaCompletado"),
    @NamedQuery(name = "SolicitudesServicio.findByEstado", query = "SELECT s FROM SolicitudesServicio s WHERE s.estado = :estado"),
    @NamedQuery(name = "SolicitudesServicio.findByUrl", query = "SELECT s FROM SolicitudesServicio s WHERE s.url = :url")})
public class SolicitudesServicio implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_solicitud")
    private Integer idSolicitud;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_solicitud")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaSolicitud;
    @Column(name = "fecha_programada")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaProgramada;
    @Column(name = "fecha_completado")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCompletado;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 11)
    @Column(name = "estado")
    private String estado;
    @Lob
    @Size(max = 65535)
    @Column(name = "observaciones_cliente")
    private String observacionesCliente;
    @Size(max = 500)
    @Column(name = "url")
    private String url;
    @OneToMany(mappedBy = "idSolicitud")
    private Collection<FeedbackServicio> feedbackServicioCollection;
    @JoinColumn(name = "id_cliente", referencedColumnName = "id_cliente")
    @ManyToOne
    private Personas idCliente;
    @JoinColumn(name = "id_servicio", referencedColumnName = "id_servicio")
    @ManyToOne
    private Servicios idServicio;
    @OneToMany(mappedBy = "idSolicitud")
    private Collection<AsignacionesTecnicos> asignacionesTecnicosCollection;

    public SolicitudesServicio() {
    }

    public SolicitudesServicio(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public SolicitudesServicio(Integer idSolicitud, Date fechaSolicitud, String estado) {
        this.idSolicitud = idSolicitud;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = estado;
    }

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public Date getFechaProgramada() {
        return fechaProgramada;
    }

    public void setFechaProgramada(Date fechaProgramada) {
        this.fechaProgramada = fechaProgramada;
    }

    public Date getFechaCompletado() {
        return fechaCompletado;
    }

    public void setFechaCompletado(Date fechaCompletado) {
        this.fechaCompletado = fechaCompletado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacionesCliente() {
        return observacionesCliente;
    }

    public void setObservacionesCliente(String observacionesCliente) {
        this.observacionesCliente = observacionesCliente;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @XmlTransient
    public Collection<FeedbackServicio> getFeedbackServicioCollection() {
        return feedbackServicioCollection;
    }

    public void setFeedbackServicioCollection(Collection<FeedbackServicio> feedbackServicioCollection) {
        this.feedbackServicioCollection = feedbackServicioCollection;
    }

    public Personas getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Personas idCliente) {
        this.idCliente = idCliente;
    }

    public Servicios getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(Servicios idServicio) {
        this.idServicio = idServicio;
    }

    @XmlTransient
    public Collection<AsignacionesTecnicos> getAsignacionesTecnicosCollection() {
        return asignacionesTecnicosCollection;
    }

    public void setAsignacionesTecnicosCollection(Collection<AsignacionesTecnicos> asignacionesTecnicosCollection) {
        this.asignacionesTecnicosCollection = asignacionesTecnicosCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idSolicitud != null ? idSolicitud.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SolicitudesServicio)) {
            return false;
        }
        SolicitudesServicio other = (SolicitudesServicio) object;
        if ((this.idSolicitud == null && other.idSolicitud != null) || (this.idSolicitud != null && !this.idSolicitud.equals(other.idSolicitud))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entity.SolicitudesServicio[ idSolicitud=" + idSolicitud + " ]";
    }
    
}
