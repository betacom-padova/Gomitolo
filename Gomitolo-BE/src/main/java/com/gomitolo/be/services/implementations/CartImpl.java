package com.gomitolo.be.services.implementations;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.CartReq;
import com.gomitolo.be.exceptions.GomitoloException;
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
	private final ICartServices cartS;

	@Override
	@Transactional
	public void create(CartReq req, Integer userID) throws Exception {
		log.debug("create {}", req);
		if (cartR.existsById(req.getId()))
			throw new GomitoloException("cart-id-exists");

		User u = userR.findById(userID)
				.orElseThrow(() -> new GomitoloException("usr-no-id"));

		Cart c = new Cart();
		c.setUser(u);

		cartR.save(c);
	}

	@Override
	@Transactional
	public void delete(Integer id) throws Exception {
		log.debug("delete cart {}", id);
		Cart c = cartS.findByUserId(id)
				.orElseThrow(() -> new GomitoloException("cart-ntfnd"));

		cartR.delete(c);
	}

	@Override
	public Optional<Cart> findByUserId(Integer userId) throws Exception {
		return cartR.findByUserId(userId);
	}

}
