package com.gomitolo.be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Messages;
import com.gomitolo.be.models.MessagesID;

public interface IMessageRepository extends JpaRepository <Messages, MessagesID>{

}
