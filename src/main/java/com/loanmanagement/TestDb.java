package com.loanmanagement;

import com.loanmanagement.config.JpaUtil;
import jakarta.persistence.EntityManager;

public final class TestDb {

    private TestDb() {}

    public static void clean() {
        String url = System.getenv("DB_URL");

        if (url == null || !url.endsWith("_test")) {
            throw new IllegalStateException(
                    "Not a test database: " + url);
        }

        EntityManager em = JpaUtil.createEntityManager();

        try {
            em.getTransaction().begin();

            em.createNativeQuery(
                            "TRUNCATE TABLE payments, loans, clients RESTART IDENTITY CASCADE")
                    .executeUpdate();

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}