
package Entity;

import java.io.Serializable;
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
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 *
 * @author nelxo
 */
@Entity
@Table(name = "direcciones")
@NamedQueries({
    @NamedQuery(name = "Direcciones.findAll", query = "SELECT d FROM Direcciones d"),
    @NamedQuery(name = "Direcciones.findByIdDirecciones", query = "SELECT d FROM Direcciones d WHERE d.idDirecciones = :idDirecciones"),
    @NamedQuery(name = "Direcciones.findByTipoUbicacion", query = "SELECT d FROM Direcciones d WHERE d.tipoUbicacion = :tipoUbicacion"),
    @NamedQuery(name = "Direcciones.findByDireccion", query = "SELECT d FROM Direcciones d WHERE d.direccion = :direccion"),
    @NamedQuery(name = "Direcciones.findByNombreLugar", query = "SELECT d FROM Direcciones d WHERE d.nombreLugar = :nombreLugar"),
    @NamedQuery(name = "Direcciones.findByNumeroLocal", query = "SELECT d FROM Direcciones d WHERE d.numeroLocal = :numeroLocal"),
    @NamedQuery(name = "Direcciones.findByNumeroOficina", query = "SELECT d FROM Direcciones d WHERE d.numeroOficina = :numeroOficina"),
    @NamedQuery(name = "Direcciones.findByBloque", query = "SELECT d FROM Direcciones d WHERE d.bloque = :bloque"),
    @NamedQuery(name = "Direcciones.findByInterior", query = "SELECT d FROM Direcciones d WHERE d.interior = :interior"),
    @NamedQuery(name = "Direcciones.findByApartamento", query = "SELECT d FROM Direcciones d WHERE d.apartamento = :apartamento"),
    @NamedQuery(name = "Direcciones.findByManzana", query = "SELECT d FROM Direcciones d WHERE d.manzana = :manzana"),
    @NamedQuery(name = "Direcciones.findByBarrio", query = "SELECT d FROM Direcciones d WHERE d.barrio = :barrio"),
    @NamedQuery(name = "Direcciones.findByLocalidad", query = "SELECT d FROM Direcciones d WHERE d.localidad = :localidad"),
    @NamedQuery(name = "Direcciones.findByCiudad", query = "SELECT d FROM Direcciones d WHERE d.ciudad = :ciudad"),
    @NamedQuery(name = "Direcciones.findByUrl", query = "SELECT d FROM Direcciones d WHERE d.url = :url")})
public class Direcciones implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_direcciones")
    private Integer idDirecciones;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "tipo_ubicacion")
    private String tipoUbicacion;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "direccion")
    private String direccion;
    @Size(max = 255)
    @Column(name = "nombre_lugar")
    private String nombreLugar;
    @Size(max = 50)
    @Column(name = "Numero_Local")
    private String numeroLocal;
    @Size(max = 50)
    @Column(name = "Numero_Oficina")
    private String numeroOficina;
    @Size(max = 50)
    @Column(name = "Bloque")
    private String bloque;
    @Size(max = 50)
    @Column(name = "Interior")
    private String interior;
    @Size(max = 50)
    @Column(name = "apartamento")
    private String apartamento;
    @Size(max = 50)
    @Column(name = "manzana")
    private String manzana;
    @Size(max = 255)
    @Column(name = "barrio")
    private String barrio;
    @Size(max = 255)
    @Column(name = "localidad")
    private String localidad;
    @Size(max = 255)
    @Column(name = "ciudad")
    private String ciudad;
    @Size(max = 500)
    @Column(name = "url")
    private String url;
    @Lob
    @Size(max = 65535)
    @Column(name = "informacion_adicional")
    private String informacionAdicional;
    @JoinColumn(name = "id_cliente", referencedColumnName = "id_cliente")
    @ManyToOne
    private Personas idCliente;

    public Direcciones() {
    }

    public Direcciones(Integer idDirecciones) {
        this.idDirecciones = idDirecciones;
    }

    public Direcciones(Integer idDirecciones, String tipoUbicacion, String direccion) {
        this.idDirecciones = idDirecciones;
        this.tipoUbicacion = tipoUbicacion;
        this.direccion = direccion;
    }

    public Integer getIdDirecciones() {
        return idDirecciones;
    }

    public void setIdDirecciones(Integer idDirecciones) {
        this.idDirecciones = idDirecciones;
    }

    public String getTipoUbicacion() {
        return tipoUbicacion;
    }

    public void setTipoUbicacion(String tipoUbicacion) {
        this.tipoUbicacion = tipoUbicacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getNombreLugar() {
        return nombreLugar;
    }

    public void setNombreLugar(String nombreLugar) {
        this.nombreLugar = nombreLugar;
    }

    public String getNumeroLocal() {
        return numeroLocal;
    }

    public void setNumeroLocal(String numeroLocal) {
        this.numeroLocal = numeroLocal;
    }

    public String getNumeroOficina() {
        return numeroOficina;
    }

    public void setNumeroOficina(String numeroOficina) {
        this.numeroOficina = numeroOficina;
    }

    public String getBloque() {
        return bloque;
    }

    public void setBloque(String bloque) {
        this.bloque = bloque;
    }

    public String getInterior() {
        return interior;
    }

    public void setInterior(String interior) {
        this.interior = interior;
    }

    public String getApartamento() {
        return apartamento;
    }

    public void setApartamento(String apartamento) {
        this.apartamento = apartamento;
    }

    public String getManzana() {
        return manzana;
    }

    public void setManzana(String manzana) {
        this.manzana = manzana;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getInformacionAdicional() {
        return informacionAdicional;
    }

    public void setInformacionAdicional(String informacionAdicional) {
        this.informacionAdicional = informacionAdicional;
    }

    public Personas getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Personas idCliente) {
        this.idCliente = idCliente;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idDirecciones != null ? idDirecciones.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Direcciones)) {
            return false;
        }
        Direcciones other = (Direcciones) object;
        if ((this.idDirecciones == null && other.idDirecciones != null) || (this.idDirecciones != null && !this.idDirecciones.equals(other.idDirecciones))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entity.Direcciones[ idDirecciones=" + idDirecciones + " ]";
    }
    
}
