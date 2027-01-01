package org.example.service.impl;

import jakarta.transaction.Transactional;
import jdk.swing.interop.SwingInterOpUtils;
import org.example.converter.TempConverter;
import org.example.dto.*;
import org.example.entity.OrderEntity;
import org.example.entity.OrderItemEntity;
import org.example.exception.exceptions.EmptyCartException;
import org.example.exception.exceptions.InstanceNotFoundException;
import org.example.exception.exceptions.OutOfStockException;
import org.example.repository.OrderItemRepository;
import org.example.repository.OrderRepository;
import org.example.service.*;
import org.example.utils.TimeConversionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final TempConverter tempConverter;
    private final TimeConversionUtils timeConversionUtils;
    private final CustomerService customerService;
    private final CartService cartService;
    private final CartItemService cartItemService;
    private final ProductService productService;
    private final AddressService addressService;
    private final UserService userService;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository, TempConverter tempConverter, TimeConversionUtils timeConversionUtils, CustomerService customerService, CartService cartService, CartItemService cartItemService, ProductService productService, AddressService addressService, UserService userService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.tempConverter = tempConverter;
        this.timeConversionUtils = timeConversionUtils;
        this.customerService = customerService;
        this.cartService = cartService;
        this.cartItemService = cartItemService;
        this.productService = productService;
        this.addressService = addressService;
        this.userService = userService;
    }

    @Override
    public List<OrderDto> findMyOrders() {
        Integer customerId = customerService.getCurrentCustomer().getId();

        return orderRepository.findAllByCustomerId(customerId)
                .stream()
                .map(tempConverter::entityToDto)
                .toList();
    }

    @Override
    public OrderDto findMyOrderById(Integer orderId) {
        Integer customerId = customerService.getCurrentCustomer().getId();
        OrderDto order = findById(orderId);

        if (!Objects.equals(order.getCustomerId(), customerId)) {
            throw new InstanceNotFoundException("Order with id " + orderId + " was not found");
        }

        return order;
    }

    @Override
    public List<OrderDto> findAll() {
        List<OrderEntity> orderEntities = orderRepository.findAll();
        List<OrderDto> returnValue = new ArrayList<>();

        orderEntities.forEach(i -> {
            returnValue.add(tempConverter.entityToDto(i));
        });
        return returnValue;
    }

    @Override
    public OrderDto findById(Integer orderId) {
        OrderEntity orderEntity = orderRepository.findById(orderId).orElse(null);

        if (orderEntity != null) {
            return tempConverter.entityToDto(orderEntity);
        } else  {
            throw new InstanceNotFoundException("Order with id " + orderId + " was not found");
        }
    }

    @Transactional
    @Override
    public OrderDto addOrder() {

        CustomerDto currentCustomer = customerService.getCurrentCustomer();
        AddressDto currentAddress = addressService.getAddressById(currentCustomer.getAddressId());
        UserDto currentUser = userService.getUserById(currentCustomer.getUserId());

        PurchaserDetailsDto purchaserDetailsDto = new PurchaserDetailsDto(currentUser.getFirstname(), currentUser.getLastname(), currentUser.getEmail(), currentCustomer.getCustomerPhone());

        CartDto currentCart = cartService.getCartById(currentCustomer.getCartId());

        List<CartItemDto> currentCartItems = cartItemService.getAllByCartId(currentCart.getId());

        if(currentCartItems.isEmpty()) {
            throw new EmptyCartException("Cannot create an order from an empty cart");
        }


        Double price = currentCart.getPrice();

        OrderDto newOrder = new OrderDto();

        newOrder.setCustomerId(currentCustomer.getId());
        newOrder.setOrderPrice(price);
        newOrder.setOrderAddress(tempConverter.addresDtoToOrderAddressDto(currentAddress));
        newOrder.setPurchaserDetails(purchaserDetailsDto);

        OrderEntity orderEntity = tempConverter.dtoToEntity(newOrder);
        orderEntity.setCreatedTime(timeConversionUtils.getCurrentMexicoTimestamp());

        OrderEntity storedValue = orderRepository.save(orderEntity);

        for (CartItemDto cartItemDto : currentCartItems) {

            ProductDto currentProduct = productService.getProductById(cartItemDto.getProductId());

            if (cartItemDto.getQuantity() > currentProduct.getStock()) {
                throw new OutOfStockException("insufficient stock from " + currentProduct.getName());
            }

            OrderItemDto orderItemDto = new OrderItemDto();
            OrderProductDto orderProductDto = new OrderProductDto();

            orderItemDto.setOrderId(storedValue.getId());
            orderItemDto.setQuantity(cartItemDto.getQuantity());
            orderItemDto.setItemPrice(cartItemDto.getTotalPrice());

            orderProductDto.setName(currentProduct.getName());
            orderProductDto.setPrice(currentProduct.getPrice());
            orderProductDto.setDiscount(currentProduct.getDiscount());

            orderItemDto.setOrderProduct(orderProductDto);

            OrderItemEntity orderItemStored = orderItemRepository.save(tempConverter.dtoToEntity(orderItemDto));
            storedValue.getOrderItems().add(orderItemStored);

            // update the product stock
            currentProduct.setStock((currentProduct.getStock() - cartItemDto.getQuantity()));
            productService.updateProduct(currentProduct.getId(), currentProduct);

        }

        orderRepository.save(storedValue);
        cartService.clearCart();

        return tempConverter.entityToDto(storedValue);
    }

    @Override
    public void deleteById(Integer orderId) {
        findById(orderId);
        orderRepository.deleteById(orderId);
    }
}
