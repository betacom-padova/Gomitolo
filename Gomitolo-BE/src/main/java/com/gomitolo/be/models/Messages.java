package com.gomitolo.be.models;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table (name="system_messages")
public class Messages {
	
	@EmbeddedId
	private MessagesID msgID;
	
	private String message;
}
