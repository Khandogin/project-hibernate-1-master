//package com.game.repository;
//
//import com.game.entity.Player;
//import jakarta.persistence.Query;
//import org.hibernate.Session;
//import org.hibernate.Transaction;
//import org.hibernate.query.NativeQuery;
//import org.springframework.stereotype.Repository;
//import org.hibernate.SessionFactory;
//import org.hibernate.cfg.Configuration;
//import org.hibernate.cfg.Environment;
//
//import jakarta.annotation.PreDestroy;
//import java.util.List;
//import java.util.Optional;
//import java.util.Properties;
//
//@Repository(value = "db")
//public class PlayerRepositoryDB implements IPlayerRepository {
//
//    private final SessionFactory sessionFactory;
//
//    public PlayerRepositoryDB() {
//        Configuration configuration = new Configuration();
//        Properties properties = new Properties();
//
//        properties.put(Environment.DRIVER, "com.mysql.cj.jdbc.Driver");
//        properties.put(Environment.URL, "jdbc:mysql://localhost:3306/game_db?useSSL=false&serverTimezone=UTC");
//        properties.put(Environment.USER, "root");
//        properties.put(Environment.PASS, "root");
//        properties.put(Environment.DIALECT, "org.hibernate.dialect.MySQL8Dialect");
//        properties.put(Environment.HBM2DDL_AUTO, "update");
//        properties.put(Environment.SHOW_SQL, "true");
//
//        configuration.setProperties(properties);
//        configuration.addAnnotatedClass(Player.class);
//
//        this.sessionFactory = configuration.buildSessionFactory();
//    }
//
//    @Override
//    @SuppressWarnings("unchecked")
//    public List<Player> getAll(int pageNumber, int pageSize) {
//        try (Session session = sessionFactory.openSession()) {
//            // Calculate offset for pagination
//            int offset = (pageNumber - 1) * pageSize;
//
//            // Native SQL query for pagination
//            String sql = "SELECT * FROM player LIMIT :pageSize OFFSET :offset";
//            NativeQuery<Player> query = session.createNativeQuery(sql, Player.class);
//            query.setParameter("pageSize", pageSize);
//            query.setParameter("offset", offset);
//
//            return query.getResultList();
//        }
//    }
//
//    @Override
//    public int getAllCount() {
//        try (Session session = sessionFactory.openSession()) {
//            // Using NamedQuery defined in Player entity
//            Query<Long> query = session.createNamedQuery("Player.countAll", Long.class);
//            return query.getSingleResult().intValue();
//        }
//    }
//
//    @Override
//    public Player save(Player player) {
//        try (Session session = sessionFactory.openSession()) {
//            Transaction transaction = session.beginTransaction();
//            try {
//                session.persist(player);
//                transaction.commit();
//                return player;
//            } catch (Exception e) {
//                transaction.rollback();
//                throw e;
//            }
//        }
//    }
//
//    @Override
//    public Player update(Player player) {
//        try (Session session = sessionFactory.openSession()) {
//            Transaction transaction = session.beginTransaction();
//            try {
//                Player updatedPlayer = session.merge(player);
//                transaction.commit();
//                return updatedPlayer;
//            } catch (Exception e) {
//                transaction.rollback();
//                throw e;
//            }
//        }
//    }
//
//    @Override
//    public Optional<Player> findById(long id) {
//        try (Session session = sessionFactory.openSession()) {
//            Player player = session.get(Player.class, id);
//            return Optional.ofNullable(player);
//        }
//    }
//
//    @Override
//    public void delete(Player player) {
//        try (Session session = sessionFactory.openSession()) {
//            Transaction transaction = session.beginTransaction();
//            try {
//                session.remove(player);
//                transaction.commit();
//            } catch (Exception e) {
//                transaction.rollback();
//                throw e;
//            }
//        }
//    }
//
//    @PreDestroy
//    public void beforeStop() {
//        if (sessionFactory != null) {
//            sessionFactory.close();
//        }
//    }
//}
package com.game.repository;

import com.game.entity.Player;
import org.springframework.stereotype.Repository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.Query;

import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

@Repository(value = "db")
public class PlayerRepositoryDB implements IPlayerRepository {

    private final SessionFactory sessionFactory;

    public PlayerRepositoryDB() {
        Configuration configuration = new Configuration();
        Properties properties = new Properties();

        properties.put(Environment.DRIVER, "com.p6spy.engine.spy.P6SpyDriver");
        properties.put(Environment.URL, "jdbc:p6spy:mysql://localhost:3306/rpg");
        properties.put(Environment.USER, "root");
        properties.put(Environment.PASS, "root");
        properties.put(Environment.DIALECT, "org.hibernate.dialect.MySQL8Dialect");
        properties.put(Environment.HBM2DDL_AUTO, "update");
        properties.put(Environment.SHOW_SQL, "true");

        configuration.setProperties(properties);
        configuration.addAnnotatedClass(Player.class);

        this.sessionFactory = configuration.buildSessionFactory();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Player> getAll(int pageNumber, int pageSize) {
        try (Session session = sessionFactory.openSession()) {
            int offset = (pageNumber - 1) * pageSize;
            String sql = "SELECT * FROM player LIMIT :pageSize OFFSET :offset";
            NativeQuery<Player> query = session.createNativeQuery(sql, Player.class);
            query.setParameter("pageSize", pageSize);
            query.setParameter("offset", offset);

            return query.getResultList();
        }
    }

    @Override
    public int getAllCount() {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(p) FROM Player p", Long.class);
            return query.getSingleResult().intValue();
        }
    }

    @Override
    public Player save(Player player) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.persist(player);
                transaction.commit();
                return player;
            } catch (Exception e) {
                transaction.rollback();
                throw e;
            }
        }
    }

    @Override
    public Player update(Player player) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Player updatedPlayer = (Player) session.merge(player);
                transaction.commit();
                return updatedPlayer;
            } catch (Exception e) {
                transaction.rollback();
                throw e;
            }
        }
    }

    @Override
    public Optional<Player> findById(long id) {
        try (Session session = sessionFactory.openSession()) {
            Player player = session.get(Player.class, id);
            return Optional.ofNullable(player);
        }
    }

    @Override
    public void delete(Player player) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.remove(player);
                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                throw e;
            }
        }
    }

    @PreDestroy
    public void beforeStop() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}