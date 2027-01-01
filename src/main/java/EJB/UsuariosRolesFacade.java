package EJB;

import Entity.UsuariosRoles;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

@Stateless
public class UsuariosRolesFacade extends AbstractFacade<UsuariosRoles> implements UsuariosRolesFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public UsuariosRolesFacade() {
        super(UsuariosRoles.class);
    }

    @Override
    public void create(UsuariosRoles entity) {
        if (entity != null) {
            if (entity.getIdUsuario() != null && entity.getIdUsuario().getIdUsuario() != null) {
                entity.setIdUsuario(em.getReference(Entity.Usuarios.class, entity.getIdUsuario().getIdUsuario()));
            }
            if (entity.getIdRol() != null && entity.getIdRol().getIdRol() != null) {
                entity.setIdRol(em.getReference(Entity.Roles.class, entity.getIdRol().getIdRol()));
            }
        }
        super.create(entity);
        em.flush();
        if (em.getEntityManagerFactory() != null && em.getEntityManagerFactory().getCache() != null) {
            em.getEntityManagerFactory().getCache().evict(Entity.Usuarios.class);
        }
    }

    @Override
    public List<UsuariosRoles> findByUsuario(Integer idUsuario) {
        TypedQuery<UsuariosRoles> query = em.createQuery(
                "SELECT ur FROM UsuariosRoles ur LEFT JOIN FETCH ur.idRol WHERE ur.idUsuario.idUsuario = :idUsuario",
                UsuariosRoles.class);
        query.setParameter("idUsuario", idUsuario);
        return query.getResultList();
    }

    @Override
    public void deleteByUsuario(Integer idUsuario) {
        em.createQuery("DELETE FROM UsuariosRoles ur WHERE ur.idUsuario.idUsuario = :idUsuario")
                .setParameter("idUsuario", idUsuario)
                .executeUpdate();
        if (em.getEntityManagerFactory() != null && em.getEntityManagerFactory().getCache() != null) {
            em.getEntityManagerFactory().getCache().evict(Entity.Usuarios.class);
        }
    }

    @Override
    public long countByRol(Integer idRol) {
        Long count = em.createQuery(
                "SELECT COUNT(ur) FROM UsuariosRoles ur WHERE ur.idRol.idRol = :idRol",
                Long.class)
                .setParameter("idRol", idRol)
                .getSingleResult();
        return count != null ? count : 0L;
    }
}
