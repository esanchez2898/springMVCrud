package org.example.service.impl;

import jakarta.inject.Provider;
import jakarta.transaction.Transactional;
import org.example.converter.TempConverter;
import org.example.dto.CartItemDto;
import org.example.dto.CustomerDto;
import org.example.dto.ProductDto;
import org.example.entity.CartItemEntity;
import org.example.exception.exceptions.InstanceNotFoundException;
import org.example.exception.exceptions.OutOfStockException;
import org.example.repository.CartItemRepository;
import org.example.service.CartItemService;
import org.example.service.CartService;
import org.example.service.CustomerService;
import org.example.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.security.auth.login.CredentialNotFoundException;
import javax.swing.text.html.Option;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CartItemServiceImpl implements CartItemService {

    private final CartItemRepository cartItemRepository;
    private final CustomerService customerService;
    private final CartService cartService;
    private final TempConverter converter;
    private final Provider<ProductService> productServiceProvider;

    @Autowired
    public CartItemServiceImpl(CartItemRepository cartItemRepository, CustomerService customerService, CartService cartService, TempConverter converter, Provider<ProductService> productServiceProvider) {
        this.cartItemRepository = cartItemRepository;
        this.customerService = customerService;
        this.cartService = cartService;
        this.converter = converter;
        this.productServiceProvider = productServiceProvider;
    }

    @Override
    @Transactional
    public CartItemDto addItem(Integer productId) {

        ProductDto productDto = productServiceProvider.get().getProductById(productId);

        int n = 1;
        CustomerDto customer = customerService.getCurrentCustomer();
        Integer cartId = customer.getCartId();

        List<CartItemDto> cartItemDtos = getAllByCartId(cartId);
        CartItemDto cartItemDto = new CartItemDto();

        for (CartItemDto item : cartItemDtos) {
            if (Objects.equals(item.getProductId(), productId)) {
                 n = item.getQuantity() + 1;
                 cartItemDto.setId(item.getId());
            }
        }

        cartItemDto.setCartId(cartId);
        cartItemDto.setProductId(productId);
        cartItemDto.setQuantity(n);


        if (cartItemDto.getQuantity() > productDto.getStock()) {
            throw new OutOfStockException("insufficient stock from " + productDto.getName());
        }

        CartItemEntity cartItemSaved = cartItemRepository.save(converter.dtoToEntity(cartItemDto));

        cartService.refreshCartState(cartId);

        return converter.entityToDto(cartItemSaved);
    }

    @Override
    public void updateItem(Integer productId) {

        List<CartItemDto> cartItems = getAllByProductId(productId);

        cartItems.forEach(item -> {
            cartItemRepository.save(converter.dtoToEntity(item));
        });


    }

    @Transactional
    @Override
    public void removeItem(Integer itemId) {
        String message = "Item with id " + itemId + " was not found";
        CartItemEntity cartItem = cartItemRepository.findById(itemId).orElseThrow(
                () -> new InstanceNotFoundException(message)
        );

        // Make sure the item belongs to the current customer's cart
        Integer cartIdCurrentCustomer = customerService.getCurrentCustomer().getCartId();
        Integer cartIdItemRequest = cartItem.getCart().getId();

        if (!Objects.equals(cartIdCurrentCustomer, cartIdItemRequest)) {
            throw new InstanceNotFoundException(message);
        }

        // Before
        //cartItemRepository.deleteById(cartItem.getId());

        // After: orphanRemoval = true deletes the row for us
        cartItem.getCart().getCartItems().remove(cartItem);

        cartService.refreshCartState(cartIdItemRequest);
    }

    @Override
    public List<CartItemDto> getAllByProductId(Integer productId) {

        List<CartItemEntity> cartItems = cartItemRepository.findAllByProductId(productId);
        List<CartItemDto> returnValue = new ArrayList<>();

        for (CartItemEntity item : cartItems) {
            returnValue.add(converter.entityToDto(item));
        }
        return returnValue;
    }

    @Override
    public List<CartItemDto> getAllByCartId(Integer cartId) {
        List<CartItemEntity> cartItems = cartItemRepository.findAllByCartId(cartId);
        List<CartItemDto> returnValue = new ArrayList<>();

        for (CartItemEntity item : cartItems) {
            returnValue.add(converter.entityToDto(item));
        }
        return returnValue;
    }
}
