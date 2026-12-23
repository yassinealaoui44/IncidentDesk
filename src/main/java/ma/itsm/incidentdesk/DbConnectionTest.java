package ma.itsm.incidentdesk;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.Map;

public class DbConnectionTest {

    public static void main(String[] args) {

        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException("DB_PASSWORD is missing");
        }

        try (EntityManagerFactory emf =
                     Persistence.createEntityManagerFactory(
                             "incidentdeskPU",
                             Map.of("jakarta.persistence.jdbc.password", password)
                     );
             EntityManager em = emf.createEntityManager()) {

            Object result = em.createNativeQuery(
                    "SELECT current_database()"
            ).getSingleResult();

            System.out.println("Connected to: " + result);
        }
    }
}