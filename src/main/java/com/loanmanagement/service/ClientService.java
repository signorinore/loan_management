
package com.loanmanagement.service;

import com.loanmanagement.dao.ClientDAO;
import com.loanmanagement.dao.impl.JpaClientDAO;
import com.loanmanagement.model.Client;

import java.util.List;
import java.util.Optional;

public class ClientService {

    private final ClientDAO clientDAO;

    // Default constructor for application use
    public ClientService() {
        this(new JpaClientDAO());
    }

    // Constructor injection for testing
    public ClientService(ClientDAO clientDAO) {
        this.clientDAO = clientDAO;
    }

    // Register a new client
    public Client createClient(Client client) {

        validateClient(client);

        if (clientDAO.findByEmail(client.getEmail()).isPresent()) {
            throw new IllegalStateException(
                    "A client with this email already exists");
        }

        return clientDAO.save(client);
    }

    // Find a client by ID
    public Optional<Client> getClientById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Client ID must be positive");
        }

        return clientDAO.findById(id);
    }

    // Retrieve all clients
    public List<Client> getAllClients() {
        return clientDAO.findAll();
    }

    // Find a client by email
    public Optional<Client> getClientByEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty");
        }

        return clientDAO.findByEmail(email.trim());
    }

    // Update an existing client
    public Client updateClient(Client client) {

        validateClient(client);

        if (client.getId() == null || client.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Client ID is required for update");
        }

        Optional<Client> existingClient =
                clientDAO.findById(client.getId());

        if (existingClient.isEmpty()) {
            throw new IllegalArgumentException(
                    "Client does not exist");
        }

        Optional<Client> emailOwner =
                clientDAO.findByEmail(client.getEmail());

        if (emailOwner.isPresent()
                && !emailOwner.get().getId().equals(client.getId())) {
            throw new IllegalStateException(
                    "Email is already used by another client");
        }

        return clientDAO.update(client);
    }

    // Delete a client
    public void deleteClient(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Client ID must be positive");
        }

        if (clientDAO.findById(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "Client does not exist");
        }

        clientDAO.deleteById(id);
    }

    // Validate client information
    private void validateClient(Client client) {

        if (client == null) {
            throw new IllegalArgumentException(
                    "Client cannot be null");
        }

        if (client.getFirstName() == null
                || client.getFirstName().isBlank()) {
            throw new IllegalArgumentException(
                    "First name cannot be empty");
        }

        if (client.getLastName() == null
                || client.getLastName().isBlank()) {
            throw new IllegalArgumentException(
                    "Last name cannot be empty");
        }

        if (client.getEmail() == null
                || !client.getEmail().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid email address");
        }
    }
}

