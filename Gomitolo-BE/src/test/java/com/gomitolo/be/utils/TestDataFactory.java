package com.gomitolo.be.utils;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gomitolo.be.controllers.FoodController;
import com.gomitolo.be.controllers.UserController;
import com.gomitolo.be.dto.input.FoodReq;
import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.Food;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IFoodRepository;
import com.gomitolo.be.repositories.IProductTypeRepository;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.interfaces.ICartServices;
import com.gomitolo.be.services.interfaces.IFoodServices;
import com.gomitolo.be.services.interfaces.IProductTypeServices;
import com.gomitolo.be.services.interfaces.IUserServices;

@Component
public class TestDataFactory {
	
	private final ICartRepository ICartRepository;
	@Autowired
	private IUserServices uS;
	@Autowired
	private IFoodServices foodS;
	@Autowired
	private IFoodRepository foodR;
	@Autowired
	private IUserRepository usrR;
	@Autowired
	private UserController uC;
	@Autowired
	private ICartServices cartS;
	@Autowired
	private ICartRepository cartR;
	@Autowired
	private IProductTypeServices productTypeS;
	@Autowired
	private IProductTypeRepository productTypeR;
	
	
	@Autowired
	private FoodController foodC;
	@Autowired
	private PasswordEncoder passwordEncoder;

	TestDataFactory(ICartRepository ICartRepository) {
		this.ICartRepository = ICartRepository;
	}
	
	public User createUser() throws Exception {
		
		User user = new User();

		user.setUsername("user1");
		user.setPassword(passwordEncoder.encode("user1"));
		user.setEmail("user1@gmail.com");
		user.setPhoneNumber("1111111111");
		user.setRole(UserRole.CUSTOMER);
		
		usrR.save(user);

		cartS.create(user.getIdUser());
		return user;
	}
	
	public Food createProduct() throws Exception {
		if (productTypeR.findByDescriptionIgnoreCase("FOOD").isEmpty()) {
			ProductTypeReq pt = new ProductTypeReq();
			pt.setDescription("FOOD");
			productTypeS.create(pt);
		}
		
		FoodReq food = new FoodReq();
		
		food.setCode("F100");
		food.setName("Crocchette pollo");
		food.setDescription("Crocchette per gatti");
		food.setPrice(new BigDecimal("10.00"));
		
		food.setFoodType("DRY");
		food.setExpirationDate(LocalDate.of(2027, 6, 30));
		food.setWeight(new BigDecimal("1.5"));
		food.setAgeCategory("ADULT");
		
		foodS.create(food);
		
		return foodR.findByCode("F100");
	}
	
	public Cart findCartByUser(User u) {
		
		return cartR.findByUser_IdUser(u.getIdUser()).get();
	}
	
}
