package ba.unze.demo.db;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/** Builds one shared SessionFactory; repository calls open short-lived Sessions from it. */
public final class HibernateUtil {
    private HibernateUtil() {
    }

    // A SessionFactory is expensive to build, so create it only when first needed.
    private static SessionFactory factory;

    public static synchronized SessionFactory sessionFactory() {
        if (factory == null) {
            factory = createFactory();
        }
        return factory;
    }

    public static synchronized void close() {
        if (factory != null) {
            factory.close();
            factory = null;
        }
    }

    private static SessionFactory createFactory() {
        Configuration configuration = new Configuration();
        // Register the Java class mapped to the users table.
        configuration.addAnnotatedClass(UserEntity.class);
        // Hibernate and the earlier JDBC code use the same Neon connection settings.
        configuration.setProperty("hibernate.connection.url", required("DB_URL"));
        configuration.setProperty("hibernate.connection.username", required("DB_USER"));
        configuration.setProperty("hibernate.connection.password", required("DB_PASSWORD"));
        // Flyway creates and changes tables; validate only checks that the mapping fits.
        configuration.setProperty("hibernate.hbm2ddl.auto", "validate");
        // This factory opens Sessions for individual database operations.
        return configuration.buildSessionFactory();
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set the " + name + " environment variable.");
        }
        return value;
    }
}
