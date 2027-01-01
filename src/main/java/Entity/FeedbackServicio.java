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
@Table(name = "feedback_servicio")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "FeedbackServicio.findAll", query = "SELECT f FROM FeedbackServicio f"),
    @NamedQuery(name = "FeedbackServicio.findByIdFeedback", query = "SELECT f FROM FeedbackServicio f WHERE f.idFeedback = :idFeedback"),
    @NamedQuery(name = "FeedbackServicio.findByCalificacion", query = "SELECT f FROM FeedbackServicio f WHERE f.calificacion = :calificacion"),
    @NamedQuery(name = "FeedbackServicio.findByFechaFeedback", query = "SELECT f FROM FeedbackServicio f WHERE f.fechaFeedback = :fechaFeedback")})
public class FeedbackServicio implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_feedback")
    private Integer idFeedback;
    @Column(name = "calificacion")
    private Integer calificacion;
    @Lob
    @Size(max = 65535)
    @Column(name = "comentario")
    private String comentario;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_feedback")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaFeedback;
    @JoinColumn(name = "id_solicitud", referencedColumnName = "id_solicitud")
    @ManyToOne
    private SolicitudesServicio idSolicitud;

    public FeedbackServicio() {
    }

    public FeedbackServicio(Integer idFeedback) {
        this.idFeedback = idFeedback;
    }

    public FeedbackServicio(Integer idFeedback, Date fechaFeedback) {
        this.idFeedback = idFeedback;
        this.fechaFeedback = fechaFeedback;
    }

    public Integer getIdFeedback() {
        return idFeedback;
    }

    public void setIdFeedback(Integer idFeedback) {
        this.idFeedback = idFeedback;
    }

    public Integer getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(Integer calificacion) {
        this.calificacion = calificacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Date getFechaFeedback() {
        return fechaFeedback;
    }

    public void setFechaFeedback(Date fechaFeedback) {
        this.fechaFeedback = fechaFeedback;
    }

    public SolicitudesServicio getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(SolicitudesServicio idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idFeedback != null ? idFeedback.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FeedbackServicio)) {
            return false;
        }
        FeedbackServicio other = (FeedbackServicio) object;
        if ((this.idFeedback == null && other.idFeedback != null) || (this.idFeedback != null && !this.idFeedback.equals(other.idFeedback))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entity.FeedbackServicio[ idFeedback=" + idFeedback + " ]";
    }
    
}
