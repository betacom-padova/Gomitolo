package com.gomitolo.be;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import com.gomitolo.be.user.UserControllerTest;

@Suite
@SelectClasses({
	UserControllerTest.class,
})
public class SuiteClass {

}
