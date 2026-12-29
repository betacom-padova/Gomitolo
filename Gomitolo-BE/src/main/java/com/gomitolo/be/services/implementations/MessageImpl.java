package com.gomitolo.be.services.implementations;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.gomitolo.be.models.Messages;
import com.gomitolo.be.models.MessagesID;
import com.gomitolo.be.repositories.IMessageRepository;
import com.gomitolo.be.services.interfaces.IMessageServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class MessageImpl implements IMessageServices {

	private final IMessageRepository msgR;

	@Value("${lang}")
	private String lang;

	@Override
	public String get(String code) {
		String r = null;
		Optional<Messages> m = msgR.findById(new MessagesID(lang, code));
		if (m.isEmpty())
			r = code;
		else
			r = m.get().getMessage();

		return r;
	}

	// ==============================
	// SAFE MESSAGE LOCALIZATION
	// ==============================

	@Override
	public String getSafe(String code, String fallback) {

		// Reject missing or invalid application error codes
		if (code == null || code.isBlank() || !code.matches("[a-zA-Z0-9-]{1,50}")) {

			return fallback;
		}

		try {

			// Retrieve the localized message
			return msgR.findById(new MessagesID(lang, code)).map(Messages::getMessage)
					.filter(message -> !message.isBlank()).orElse(fallback);

		} catch (RuntimeException e) {

			// Avoid exposing database or exception details
			log.warn("Message localization failed: {}", e.getClass().getSimpleName());

			return fallback;
		}
	}

}