package com.gomitolo.be.models;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.gomitolo.be.enums.AgeCategory;
import com.gomitolo.be.enums.FoodType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Entity
@ToString(callSuper=true)
@Table(name = "food")
public class Food extends Product {

    @Enumerated(EnumType.STRING)
    @Column(name = "food_type", nullable = false, length = 20)
    private FoodType foodType;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(
            nullable = false,
            precision = 6,
            scale = 2
    )
    private BigDecimal weight;

    @Column(length = 50)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_category", nullable = false, length = 20)
    private AgeCategory ageCategory;

}
