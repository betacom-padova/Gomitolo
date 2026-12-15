package com.gomitolo.be.configurations;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.gomitolo.be.models.Messages;
import com.gomitolo.be.models.MessagesID;
import com.gomitolo.be.repositories.IMessageRepository;

import jakarta.persistence.EntityManager;

@DataJpaTest
@ActiveProfiles("test")
public class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private IMessageRepository msgR;

    @Autowired
    private EntityManager entityManager;

    // ========================================
    // DATABASE CONNECTION
    // ========================================

    @Test
    public void testDatabaseConnection() throws Exception {

        // Open a connection to the test database
        try (Connection connection = dataSource.getConnection()) {

            // Verify that the connection is available
            assertNotNull(connection);
            assertFalse(connection.isClosed());

            // Verify that the database is H2
            assertEquals(
                    "H2",
                    connection.getMetaData().getDatabaseProductName()
            );

            // Verify that the database is running in memory
            assertTrue(
                    connection.getMetaData().getURL()
                            .startsWith("jdbc:h2:mem:")
            );
        }
    }

    // ========================================
    // SYSTEM MESSAGES TABLE
    // ========================================

    @Test
    public void systemMessagesTableIsAccessible() {

        // Verify that the table exists and can be accessed
        assertDoesNotThrow(() -> msgR.count());
    }

    // ========================================
    // SYSTEM MESSAGES PERSISTENCE
    // ========================================

    @Test
    public void saveAndRetrieveSystemMessage() {

        // Create the composite primary key
        MessagesID messageId = new MessagesID(
                "IT",
                "test-message"
        );

        // Create a test message
        Messages message = new Messages();
        message.setMsgID(messageId);
        message.setMessage("Messaggio di test");

        // Persist the message in the H2 database
        msgR.saveAndFlush(message);

        // Clear the persistence context to force a database read
        entityManager.clear();

        // Retrieve the persisted message
        Messages savedMessage = msgR.findById(messageId)
                .orElseThrow();

        // Verify the persisted primary key
        assertEquals("IT", savedMessage.getMsgID().getLang());
        assertEquals("test-message", savedMessage.getMsgID().getCode());

        // Verify the persisted message
        assertEquals(
                "Messaggio di test",
                savedMessage.getMessage()
        );
    }
}