package org.example.service;

import org.example.dto.CartDto;

public interface CartService {

    CartDto getCartById(Integer cartId);
    CartDto addCart(CartDto cart);
    CartDto clearCart();
    void refreshCartState(Integer cartId);
    CartDto provideMyCart();
    void removeProductFromAllCarts(Integer productId);
    void updateProductPriceFromAllCarts(Integer productId);

}
