package com.gomitolo.be.models;

import com.gomitolo.be.enums.UserRole;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Integer idUser;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, unique = true, length = 50)
    private String username;
    
    @Column(name = "phone_number", unique = true, length = 20)
    private String phoneNumber;

//    @Column(nullable = false, length = 50)
//    private String name;
//
//    @Column(nullable = false, length = 50)
//    private String surname;
//    
//    @Column(name = "shipping_address", length = 255)
//    private String shippingAddress;
    
    @OneToOne(
    		mappedBy = "user",
    		cascade = CascadeType.ALL,
    		orphanRemoval = true
    		)
    private Cart cart;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.CUSTOMER;
}
