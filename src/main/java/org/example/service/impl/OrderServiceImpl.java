package org.example.service.impl;

import org.example.converter.TempConverter;
import org.example.dto.*;
import org.example.entity.OrderEntity;
import org.example.exception.exceptions.InstanceNotFoundException;
import org.example.repository.OrderRepository;
import org.example.service.*;
import org.example.utils.TimeConversionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final TempConverter tempConverter;
    private final TimeConversionUtils timeConversionUtils;
    private final CustomerService customerService;
    private final CartService cartService;
    private final AddressService addressService;
    private final UserService userService;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, TempConverter tempConverter, TimeConversionUtils timeConversionUtils, CustomerService customerService, CartService cartService, AddressService addressService, UserService userService) {
        this.orderRepository = orderRepository;
        this.tempConverter = tempConverter;
        this.timeConversionUtils = timeConversionUtils;
        this.customerService = customerService;
        this.cartService = cartService;
        this.addressService = addressService;
        this.userService = userService;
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

    @Override
    public OrderDto addOrder() {


        CustomerDto currentCustomer = customerService.getCurrentCustomer();
        AddressDto currentAddress = addressService.getAddressById(currentCustomer.getAddressId());
        UserDto currentUser = userService.getUserById(currentCustomer.getUserId());

        PurchaserDetailsDto purchaserDetailsDto = new PurchaserDetailsDto(currentUser.getFirstname(), currentUser.getLastname(), currentUser.getEmail(), currentCustomer.getCustomerPhone());

        CartDto currentCart = cartService.getCartById(currentCustomer.getCartId());

        Double price = currentCart.getPrice();
        List<Integer> cartItemsIds = currentCart.getCartItemsIds();

        OrderDto newOrder = new OrderDto();

        newOrder.setOrderPrice(price);
        newOrder.setOrderAddress(tempConverter.addresDtoToOrderAddressDto(currentAddress));
        newOrder.setPurchaserDetails(purchaserDetailsDto);

        OrderEntity orderEntity = tempConverter.dtoToEntity(newOrder);
        orderEntity.setCreatedTime(timeConversionUtils.getCurrentMexicoTimestamp());


        orderRepository.save(orderEntity);
        return null;
    }

    @Override
    public void deleteById(Integer orderId) {

    }
}
