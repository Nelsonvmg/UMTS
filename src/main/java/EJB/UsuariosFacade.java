package EJB;

import Entity.Usuarios;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

@Stateless
public class UsuariosFacade extends AbstractFacade<Usuarios> implements UsuariosFacadeLocal {

    @PersistenceContext(unitName = "umtechnicalservices")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public UsuariosFacade() {
        super(Usuarios.class);
    }

    @Override
    public Usuarios acceder(Usuarios us) {
        if (us == null || us.getUsername() == null || us.getPassword() == null) {
            return null;
        }
        TypedQuery<Usuarios> query = em.createQuery(
                "SELECT DISTINCT u FROM Usuarios u "
                + "LEFT JOIN FETCH u.idCliente "
                + "WHERE u.username = :username AND u.password = :password "
                + "AND (u.estado IS NULL OR u.estado = TRUE)",
                Usuarios.class);
        query.setParameter("username", us.getUsername().trim());
        query.setParameter("password", us.getPassword());
        List<Usuarios> lista = query.getResultList();
        if (lista.isEmpty()) {
            return null;
        }
        Usuarios encontrado = lista.get(0);
        List<Entity.UsuariosRoles> rolesUsuario = em.createQuery(
                "SELECT ur FROM UsuariosRoles ur LEFT JOIN FETCH ur.idRol "
                + "WHERE ur.idUsuario.idUsuario = :idUsuario",
                Entity.UsuariosRoles.class)
                .setParameter("idUsuario", encontrado.getIdUsuario())
                .getResultList();
        encontrado.setUsuariosRolesCollection(rolesUsuario);
        return encontrado;
    }

    @Override
    public List<Usuarios> findAllWithRelations() {
        TypedQuery<Usuarios> query = em.createQuery(
                "SELECT DISTINCT u FROM Usuarios u "
                + "LEFT JOIN FETCH u.idCliente "
                + "LEFT JOIN FETCH u.usuariosRolesCollection ur "
                + "LEFT JOIN FETCH ur.idRol "
                + "ORDER BY u.idUsuario ASC",
                Usuarios.class);
        return query.getResultList();
    }

    @Override
    public Usuarios findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        TypedQuery<Usuarios> query = em.createQuery(
                "SELECT u FROM Usuarios u WHERE LOWER(u.username) = LOWER(:username)",
                Usuarios.class);
        query.setParameter("username", username.trim());
        List<Usuarios> lista = query.getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }
}
