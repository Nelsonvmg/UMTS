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
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 *
 * @author nelxo
 */
@Entity
@Table(name = "tokens_recuperacion")
@NamedQueries({
    @NamedQuery(name = "TokensRecuperacion.findAll", query = "SELECT t FROM TokensRecuperacion t"),
    @NamedQuery(name = "TokensRecuperacion.findByIdToken", query = "SELECT t FROM TokensRecuperacion t WHERE t.idToken = :idToken"),
    @NamedQuery(name = "TokensRecuperacion.findByToken", query = "SELECT t FROM TokensRecuperacion t WHERE t.token = :token"),
    @NamedQuery(name = "TokensRecuperacion.findByFechaExpiracion", query = "SELECT t FROM TokensRecuperacion t WHERE t.fechaExpiracion = :fechaExpiracion")})
public class TokensRecuperacion implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_token")
    private Integer idToken;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "token")
    private String token;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_expiracion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaExpiracion;
    @JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario")
    @ManyToOne(optional = false)
    private Usuarios idUsuario;

    public TokensRecuperacion() {
    }

    public TokensRecuperacion(Integer idToken) {
        this.idToken = idToken;
    }

    public TokensRecuperacion(Integer idToken, String token, Date fechaExpiracion) {
        this.idToken = idToken;
        this.token = token;
        this.fechaExpiracion = fechaExpiracion;
    }

    public Integer getIdToken() {
        return idToken;
    }

    public void setIdToken(Integer idToken) {
        this.idToken = idToken;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Date getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(Date fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public Usuarios getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Usuarios idUsuario) {
        this.idUsuario = idUsuario;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idToken != null ? idToken.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TokensRecuperacion)) {
            return false;
        }
        TokensRecuperacion other = (TokensRecuperacion) object;
        if ((this.idToken == null && other.idToken != null) || (this.idToken != null && !this.idToken.equals(other.idToken))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entity.TokensRecuperacion[ idToken=" + idToken + " ]";
    }
    
}
