package com.gomitolo.be.services.interfaces;

public interface IMessageServices {
	
	String get(String code);

	String getSafe(String code, String fallback);
	
}
