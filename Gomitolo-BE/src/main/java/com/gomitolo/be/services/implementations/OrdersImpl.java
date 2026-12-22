
package com.gomitolo.be.services.implementations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.OrdersReq;
import com.gomitolo.be.dto.output.OrdersDTO;
import com.gomitolo.be.enums.OrderStatus;
import com.gomitolo.be.enums.PaymentMethod;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.OrderItemMap;
import com.gomitolo.be.mapper.OrdersMap;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.CartItem;
import com.gomitolo.be.models.OrderItem;
import com.gomitolo.be.models.Orders;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartItemRepository;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IOrderItemRepository;
import com.gomitolo.be.repositories.IOrdersRepository;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.interfaces.IOrdersServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrdersImpl implements IOrdersServices {

	private final IOrdersRepository ordersR;
	private final IUserRepository userR;
	private final ICartRepository cartR;
	private final ICartItemRepository cartItemR;
	private final IOrderItemRepository orderItemR;

	@Override
	@Transactional
	public void create(OrdersReq req) throws Exception {

		log.debug("create order {}", req);

		// 1. Recupero user
		User user = userR.findById(req.getUserID()).orElseThrow(() -> new GomitoloException("usr-no-id"));

		// 2. Recupero carrello
		Cart cart = cartR.findByUser_IdUser(user.getIdUser()).orElseThrow(() -> new GomitoloException("cart-ntfnd"));

		// 3. Recupero prodotti nel carrello
		List<CartItem> cartItems = cartItemR.findByCart_Id(cart.getId());

		if (cartItems.isEmpty()) {
			throw new GomitoloException("cart-empty");
		}

		// 4. Creo ordine
		Orders order = new Orders();

		order.setUser(user);
		order.setCreatedAt(LocalDateTime.now());
		order.setStatus(OrderStatus.PENDING);
		order.setPaymentMethod(PaymentMethod.valueOf(req.getPaymentMethod()));
		order.setShippingAddress(req.getShippingAddress());

		// 5. Calcolo totale
		order.setTotal(priceOf(cartItems));

		// 6. Salvo ordine
		Orders savedOrder = ordersR.save(order);

		// 7. Creo OrderItems
		List<OrderItem> orderItems = OrderItemMap.transform(cartItems, savedOrder);
		orderItemR.saveAll(orderItems);

		// 8. Svuoto il carrello
		cartItemR.deleteAll(cartItems);

		log.info("Order created successfully: {}", savedOrder.getId());
	}

	@Override
	@Transactional
	public void update(OrdersReq req) throws Exception {

		log.debug("update order {}", req);

		Orders order = ordersR.findById(req.getId()).orElseThrow(() -> new GomitoloException("order-no-id"));

		if (order.getStatus() != OrderStatus.PENDING) {
			throw new GomitoloException("order-not-editable");
		}
		
		if (req.getStatus() != null) {
			order.setStatus(OrderStatus.valueOf(req.getStatus()));
		}

		if (req.getPaymentMethod() != null) {
			order.setPaymentMethod(PaymentMethod.valueOf(req.getPaymentMethod()));
		}

		if (req.getShippingAddress() != null) {
			order.setShippingAddress(req.getShippingAddress());
		}

		ordersR.save(order);
	}

	@Override
	@Transactional
	public void delete(Integer id) throws Exception {
		log.debug("delete orders {}", id);
		Orders o = ordersR.findById(id)
				.orElseThrow(() -> new GomitoloException("orders-ntfnd"));

		ordersR.delete(o);
	}

	@Override
	public List<OrdersDTO> list() {

		List<Orders> orders = ordersR.findAll();

		return OrdersMap.buildOrdersDTO(orders);
	}

	@Override
	public List<OrdersDTO> findByUserId(Integer userId) {
		List<Orders> orders = ordersR.findByUser_IdUser(userId);
		return OrdersMap.buildOrdersDTO(orders);
	}

	private BigDecimal priceOf(List<CartItem> cartItems) {
		return cartItems.stream()
				.map(this::priceOf)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}
	
	private BigDecimal priceOf(CartItem item) {
		return item.getProduct().getPrice()
				.multiply(BigDecimal.valueOf(item.getQuantity()));
	}
	
	
	
	
	
}
