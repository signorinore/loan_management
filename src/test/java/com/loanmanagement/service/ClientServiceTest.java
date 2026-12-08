
package com.loanmanagement.service;

import com.loanmanagement.TestDb;
import com.loanmanagement.config.JpaUtil;
import com.loanmanagement.model.Client;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ClientServiceTest {

    private ClientService clientService;

    @BeforeEach
    void setUp() {
        TestDb.clean();
        clientService = new ClientService();
    }

    @AfterAll
    static void closeFactory() {
        JpaUtil.shutdown();
    }

    // Test 1: Create a client
    @Test
    void createClientShouldSaveClient() {

        Client client = new Client(
                "Aswin",
                "Raj",
                "aswin@example.com",
                "9876543210"
        );

        Client savedClient = clientService.createClient(client);

        assertNotNull(savedClient.getId());
        assertEquals("Aswin", savedClient.getFirstName());
        assertEquals("aswin@example.com", savedClient.getEmail());
    }

    // Test 2: Find a client by ID
    @Test
    void getClientByIdShouldReturnClient() {

        Client client = new Client(
                "John", "Smith",
                "john@example.com", "1234567890"
        );

        Client savedClient = clientService.createClient(client);

        Optional<Client> result =
                clientService.getClientById(savedClient.getId());

        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
    }

    // Test 3: Retrieve all clients
    @Test
    void getAllClientsShouldReturnAllClients() {

        clientService.createClient(new Client(
                "John", "Smith",
                "john@example.com", "1111111111"
        ));

        clientService.createClient(new Client(
                "Mary", "Jones",
                "mary@example.com", "2222222222"
        ));

        List<Client> clients = clientService.getAllClients();

        assertEquals(2, clients.size());
    }

    // Test 4: Find a client by email
    @Test
    void getClientByEmailShouldReturnClient() {

        clientService.createClient(new Client(
                "David", "Brown",
                "david@example.com", "3333333333"
        ));

        Optional<Client> result =
                clientService.getClientByEmail("david@example.com");

        assertTrue(result.isPresent());
        assertEquals("David", result.get().getFirstName());
    }

    // Test 5: Update an existing client
    @Test
    void updateClientShouldModifyClient() {

        Client client = clientService.createClient(new Client(
                "Peter", "Wilson",
                "peter@example.com", "4444444444"
        ));

        client.setFirstName("Peter Updated");
        client.setPhone("5555555555");

        Client updatedClient = clientService.updateClient(client);

        assertEquals("Peter Updated", updatedClient.getFirstName());
        assertEquals("5555555555", updatedClient.getPhone());
    }

    // Test 6: Delete a client
    @Test
    void deleteClientShouldRemoveClient() {

        Client client = clientService.createClient(new Client(
                "Robert", "Green",
                "robert@example.com", "6666666666"
        ));

        Long clientId = client.getId();

        clientService.deleteClient(clientId);

        Optional<Client> result =
                clientService.getClientById(clientId);

        assertTrue(result.isEmpty());
    }
}
