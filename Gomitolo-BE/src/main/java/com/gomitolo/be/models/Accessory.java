package com.gomitolo.be.models;

import com.gomitolo.be.enums.AccessorySize;
import com.gomitolo.be.enums.AccessoryType;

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
@Table(name = "accessory")
public class Accessory extends Product {

    @Column(nullable = false, length = 50)
    private String material;

    @Enumerated(EnumType.STRING)
    @Column(name = "accessory_type", nullable = false, length = 20)
    private AccessoryType accessoryType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AccessorySize size;

    @Column(length = 30)
    private String color;

}
