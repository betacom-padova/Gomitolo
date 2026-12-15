package com.gomitolo.be.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;

import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.services.interfaces.ICartServices;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@AutoConfigureMockMvc
@SpringBootTest
public class CartImplTest {

	@Autowired
	private ICartServices cartS;

	@Test
	void createUserNotFoundThrows() {

		log.debug("case createUserNotFoundThrows:");

		// nessun utente con id 999999: la riga orElseThrow lancia GomitoloException
		GomitoloException ex = assertThrows(GomitoloException.class, () -> cartS.create(999999));

		assertEquals("usr-no-id", ex.getMessage());
	}
}