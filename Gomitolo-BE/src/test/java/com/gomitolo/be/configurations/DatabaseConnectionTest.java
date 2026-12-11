package com.gomitolo.be.configurations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.gomitolo.be.models.Messages;
import com.gomitolo.be.models.MessagesID;
import com.gomitolo.be.repositories.IMessageRepository;

@DataJpaTest
@ActiveProfiles("test")
class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private IMessageRepository msgR;

    @Test
    void testH2Connection() throws SQLException {

        try (Connection connection = dataSource.getConnection()) {

            String databaseName =
                    connection.getMetaData().getDatabaseProductName();

            String databaseUrl =
                    connection.getMetaData().getURL();

            System.out.println("Database: " + databaseName);
            System.out.println("Database URL: " + databaseUrl);

            assertEquals("H2", databaseName);
            assertTrue(databaseUrl.startsWith("jdbc:h2:mem:"));
        }
    }

    @Test
    void testMessagesInitialization() {

        long count = msgR.count();

        System.out.println("Messages loaded: " + count);

        assertEquals(58L, count);
    }

    @Test
    void testMessageRetrieval() {

        MessagesID id = new MessagesID("IT", "user-ntfnd");

        Messages message = msgR.findById(id).orElseThrow();

        assertEquals(
                "Password/Username invalido",
                message.getMessage()
        );
    }
}