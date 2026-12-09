package com.gomitolo.be.enums;

public enum OrderStatus {
	PENDING,    // ordine creato, in attesa di pagamento
    CONFIRMED, 
    PROCESSING, // in elaborazione, ordine confermato ma in preparazione
    SHIPPED,
    DELIVERED,
    CANCELLED
}
