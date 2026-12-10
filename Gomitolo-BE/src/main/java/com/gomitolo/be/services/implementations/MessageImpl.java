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
		log.debug(" get {}",code);
		String r = null;
		Optional<Messages> m = msgR.findById(new MessagesID(lang, code));
		if (m.isEmpty())
			r=code;
		else
			r=m.get().getMessage();
		
		return r;
	}
}