package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.dto.output.CartItemDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.CartItemMap;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.CartItem;
import com.gomitolo.be.models.Product;
import com.gomitolo.be.repositories.ICartItemRepository;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.services.interfaces.ICartItemServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartItemImpl implements ICartItemServices{
	private final ICartItemRepository ciR;
	private final ICartRepository cR;
	private final IProductRepository pR;
	

	@Override
	public void create(CartItemReq req) throws Exception {
		log.debug("create {}", req);
		CartItem ci = new CartItem();
		Integer cartID = req.getCartID();
		Integer prodID = req.getProductID();
		Cart car = cR.findById(cartID)
				.orElseThrow(()->new GomitoloException("cart-no-id"));
		Product prod = pR.findById(prodID)
				.orElseThrow(()-> new GomitoloException("product-no-id"));
		if(ciR.existsByCart_IdAndProduct_Id(cartID, prodID)) {
			throw new GomitoloException("item-already-exists");
		}
		ci.setCart(car);
		ci.setProduct(prod);
		ci.setQuantity(req.getQuantity());
		ciR.save(ci);
	}

	@Override
	public void update(CartItemReq req) throws Exception {
		log.debug("update {}", req);
		CartItem ci = ciR.findById(req.getId())
				.orElseThrow(()->new GomitoloException("item-no-id"));
		if(req.getQuantity() <= 0) throw new GomitoloException("item-invalid-quantity");
		ci.setQuantity(req.getQuantity());
		ciR.save(ci);
	}

//	@Override
//	public void delete(Integer cartItemID) throws Exception {
//		log.debug("delete {}", cartItemID);
//		CartItem ci = ciR.findById(cartItemID)
//				.orElseThrow(() -> new GomitoloException("item-no-id"));
//		ciR.delete(ci);
//	}
	
	// list per tutti i prodotti in tutti i carrelli
	// utile per statistiche o consigli di acquisti
	@Override
	public List<CartItemDTO> list() throws Exception {
		List<CartItem> lCI = ciR.findAll();
		return CartItemMap.buildCartItemDTO(lCI);
	}
	
	// list dei prodotti di un singolo carrello
	@Override
	public List<CartItemDTO> listByCart(Integer id) throws Exception {
		if(!cR.existsById(id)) {
			throw new GomitoloException("cart-no-id");
		}
		List<CartItem> lCI = ciR.findByCart_Id(id);
		return CartItemMap.buildCartItemDTO(lCI);
	}
	

}
