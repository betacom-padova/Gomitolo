package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.dto.output.CartDTO;
import com.gomitolo.be.dto.output.CartItemDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.CartMap;
import com.gomitolo.be.mapper.CartMap;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.CartItem;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartItemRepository;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.interfaces.ICartItemServices;
import com.gomitolo.be.services.interfaces.ICartServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class CartImpl implements ICartServices {

	private final ICartRepository cartR;
	private final ICartItemRepository ciR;
	private final ICartItemServices ciS;
	private final ICartRepository cR;
	private final IProductRepository pR;
	private final IUserRepository userR;

	@Override
	@Transactional
	public void create(Integer userID) throws Exception {

		User u = userR.findById(userID)
				.orElseThrow(() -> new GomitoloException("usr-no-id"));

		Cart c = new Cart();
		c.setUser(u);

		cartR.save(c);
	}
	
	@Override
	@Transactional
	public void createItem(CartItemReq req) throws Exception {
		log.debug("add cartItem {}", req);
		Integer cartID = req.getCartID();
		Integer prodID = req.getProductID();
		CartItem ci = new CartItem();
		if(ciR.existsByCart_IdAndProduct_Id(cartID, prodID)) {
			throw new GomitoloException("cart-item-exist");
		}else {
			ci.setCart(cR.findById(cartID)
					.orElseThrow(() -> new GomitoloException("cart-no-id")));
			ci.setProduct(pR.findById(prodID)
					.orElseThrow(() -> new GomitoloException("product-no-id")));
		}
		ci.setQuantity(req.getQuantity());
		ciR.save(ci);
	}

	@Override
	@Transactional
	public void updateItem(CartItemReq req) throws Exception {
	    log.debug("update cartItemID {}", req.getId());

	    CartItem ci = ciR.findById(req.getId())
	            .orElseThrow(() -> new GomitoloException("cart-item-not-exist"));

	    Cart cart = cartR.findById(req.getCartID())
	            .orElseThrow(() -> new GomitoloException("cart-no-id"));

	    if (!ci.getCart().getId().equals(cart.getId())) {
	        throw new GomitoloException("cart-item-not-exist");
	    }

	    ci.setQuantity(req.getQuantity());
	    ciR.save(ci);
	}
	
	@Override
	public void deleteItem(Integer id) throws Exception {
		log.debug("delete cartItem {}", id);
		CartItem ci = ciR.findById(id)
				.orElseThrow(() -> new GomitoloException("cartItem-ntfnd"));
		ciR.delete(ci);
	}
	
	@Override
	public List<CartItemDTO> showCart(Integer cartID) throws Exception {
		return ciS.listByCart(cartID);
	}

	@Override
	public CartDTO getByUserId(Integer userID) throws Exception {
		Cart cart = cartR.findByUser_IdUser(userID)
				.orElseThrow(() -> new GomitoloException("usr-no-id"));
		return CartMap.buildCartDTO(cart);
	}

	@Override
	public CartDTO getMyCart(String username) throws Exception {
		Cart cart = cartR.findByUser_Username(username)
				.orElseThrow(() -> new GomitoloException("cart-no-user"));
		return CartMap.buildCartDTO(cart);
	}
	

//	@Override
//	@Transactional
//	public void delete(Integer id) throws Exception {
//		log.debug("delete cart {}", id);
//		Cart c = cartR.findByUser_IdUser(id)
//				.orElseThrow(() -> new GomitoloException("cart-ntfnd"));
//
//		cartR.delete(c);
//	}
	
}
