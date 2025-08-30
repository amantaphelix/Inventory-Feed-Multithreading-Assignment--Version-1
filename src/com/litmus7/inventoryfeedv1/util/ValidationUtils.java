package com.litmus7.inventoryfeedv1.util;

import com.litmus7.inventoryfeedv1.dto.Product;

public class ValidationUtils {
	
    public static boolean isValidSku(int sku) { 
    	return sku > 0; 
    }
    
    public static boolean isValidName(String name) { 
    	return name != null && !name.isBlank() && name.length() <= 255; 
    }
    
    public static boolean isValidQuantity(int qty) { 
    	return qty >= 0; 
    }
    
    public static boolean isValidPrice(double price) { 
    	return price >= 0.0; 
    }

    public static boolean isValidProduct(Product p) {
        return p != null && isValidSku(p.getSku()) && isValidName(p.getProductName())&& isValidQuantity(p.getQuantity()) && isValidPrice(p.getPrice());
    }
}