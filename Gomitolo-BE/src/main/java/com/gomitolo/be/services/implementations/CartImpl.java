package com.gomitolo.be.services.implementations;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.CartReq;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.interfaces.ICartServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class CartImpl implements ICartServices {

	private final ICartRepository cartR;
	private final IUserRepository userR;

	@Override
	@Transactional
	public void create(CartReq req) throws Exception {
		log.debug("create {}", req);
		if (cartR.existsById(req.getId()))
			throw new GomitoloException("cart-id-exists");

		User u = userR.findById(req.getUserID())
				.orElseThrow(() -> new GomitoloException("usr-no-id"));

		Cart c = new Cart();
		c.setUser(u);

		cartR.save(c);
	}

	@Override
	@Transactional
	public void delete(CartReq req) throws Exception {
		log.debug("delete {}", req);
		Cart c = cartR.findById(req.getId())
				.orElseThrow(() -> new GomitoloException("cart-ntfnd"));

		cartR.delete(c);
	}

}
