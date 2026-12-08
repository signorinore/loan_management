
package com.loanmanagement.dao;

import com.loanmanagement.model.Client;
import java.util.List;
import java.util.Optional;

public interface ClientDAO {

    // Save a new client
    Client save(Client client);

    // Find a client using its ID
    Optional<Client> findById(Long id);

    // Retrieve all clients
    List<Client> findAll();

    // Find a client using their email
    Optional<Client> findByEmail(String email);

    // Update an existing client
    Client update(Client client);

    // Delete a client using its ID
    void deleteById(Long id);
}

