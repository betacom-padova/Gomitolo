package com.gomitolo.be;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Gomitolo Backend - Test Suite")
@SelectPackages({
    //"com.gomitolo.be.user",
    "com.gomitolo.be.accessory",
    "com.gomitolo.be.cart",
    "com.gomitolo.be.cartItem",
    "com.gomitolo.be.configurations",
    "com.gomitolo.be.food",
    "com.gomitolo.be.messages",
    "com.gomitolo.be.orders",
    "com.gomitolo.be.product",
    "com.gomitolo.be.producttype",
    "com.gomitolo.be.user",
    "com.gomitolo.be.utils",
    "com.gomitolo.be.upload"
})
public class SuiteClassTest {

}