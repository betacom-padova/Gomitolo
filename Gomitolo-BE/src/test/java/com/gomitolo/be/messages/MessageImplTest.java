package com.gomitolo.be.messages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.gomitolo.be.models.Messages;
import com.gomitolo.be.models.MessagesID;
import com.gomitolo.be.repositories.IMessageRepository;
import com.gomitolo.be.services.implementations.MessageImpl;

@ExtendWith(MockitoExtension.class)
class MessageImplTest {

    @Mock
    private IMessageRepository msgR;

    @InjectMocks
    private MessageImpl msgS;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(msgS, "lang", "IT");
    }

    @Test
    void getExistingMessage() {

        MessagesID id = new MessagesID("IT", "user-ntfnd");

        Messages message = new Messages();
        message.setMsgID(id);
        message.setMessage("Password/Username invalido");

        when(msgR.findById(id))
                .thenReturn(Optional.of(message));

        String result = msgS.get("user-ntfnd");

        assertEquals("Password/Username invalido", result);

        verify(msgR).findById(id);
    }

    @Test
    void getNonExistingMessage() {

        MessagesID id = new MessagesID("IT", "unknown-code");

        when(msgR.findById(id))
                .thenReturn(Optional.empty());

        String result = msgS.get("unknown-code");

        assertEquals("unknown-code", result);

        verify(msgR).findById(id);
    }
}