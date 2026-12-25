package ma.itsm.incidentdesk.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.Map;
import java.util.function.Function;

public final class JpaManager {

    private static final EntityManagerFactory ENTITY_MANAGER_FACTORY =
            buildEntityManagerFactory();

    private JpaManager() {
    }

    private static EntityManagerFactory buildEntityManagerFactory() {

        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException("DB_PASSWORD is missing.");
        }

        return Persistence.createEntityManagerFactory(
                "incidentdeskPU",
                Map.of("jakarta.persistence.jdbc.password", password)
        );
    }

    public static EntityManager createEntityManager() {
        return ENTITY_MANAGER_FACTORY.createEntityManager();
    }

    public static <T> T inTransaction(Function<EntityManager, T> operation) {

        try (EntityManager em = createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();

                T result = operation.apply(em);

                transaction.commit();

                return result;

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }
    }

    public static void shutdown() {
        if (ENTITY_MANAGER_FACTORY.isOpen()) {
            ENTITY_MANAGER_FACTORY.close();
        }
    }
}