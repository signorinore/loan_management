
package com.loanmanagement.dao.impl;

import com.loanmanagement.config.JpaUtil;
import com.loanmanagement.dao.ClientDAO;
import com.loanmanagement.model.Client;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class JpaClientDAO implements ClientDAO {

    @Override
    public Client save(Client client) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            em.persist(client);
            transaction.commit();

            return client;

        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Client> findById(Long id) {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            return Optional.ofNullable(em.find(Client.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<Client> findAll() {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM Client c", Client.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        EntityManager em = JpaUtil.createEntityManager();

        try {
            List<Client> results = em.createQuery(
                            "SELECT c FROM Client c WHERE c.email = :email",
                            Client.class
                    )
                    .setParameter("email", email)
                    .getResultList();

            return results.stream().findFirst();

        } finally {
            em.close();
        }
    }

    @Override
    public Client update(Client client) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Client updatedClient = em.merge(client);

            transaction.commit();

            return updatedClient;

        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }

    @Override
    public void deleteById(Long id) {
        EntityManager em = JpaUtil.createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Client client = em.find(Client.class, id);

            if (client != null) {
                em.remove(client);
            }

            transaction.commit();

        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }
}
