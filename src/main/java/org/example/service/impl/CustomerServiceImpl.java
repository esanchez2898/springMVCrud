package org.example.service.impl;

import org.example.converter.TempConverter;
import org.example.dto.*;
import org.example.entity.CartEntity;
import org.example.entity.CustomerEntity;
import org.example.entity.UserEntity;
import org.example.exception.exceptions.CustomerNotFoundException;
import org.example.exception.exceptions.DuplicateFoundException;
import org.example.exception.exceptions.InstanceNotFoundException;
import org.example.repository.CartRepository;
import org.example.repository.CustomerRepository;
import org.example.service.AddressService;
import org.example.service.CartService;
import org.example.service.CustomerService;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CartService cartService;
    private final TempConverter converter;
    private final UserService userService;
    private final AddressService addressService;

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository, CartService cartService, TempConverter converter, UserService userService, AddressService addressService) {
        this.customerRepository = customerRepository;
        this.cartService = cartService;
        this.converter = converter;
        this.userService = userService;
        this.addressService = addressService;
    }

    @Override
    public List<CustomerDto> getAllCustomers() {

        List<CustomerEntity> returnValue = customerRepository.findAll();
        List<CustomerDto> customerDtos = new ArrayList<>();

        for (CustomerEntity c : returnValue) {
            customerDtos.add(converter.entityToDto(c));
        }

        return customerDtos;
    }

    @Override
    public CustomerDto getCustomerById(Integer customerId) {

        Optional<CustomerEntity> customerEntityOptional = customerRepository.findById(customerId);

        if (customerEntityOptional.isEmpty()) {
            throw new CustomerNotFoundException("Customer was not found");
        }

        return converter.entityToDto(customerEntityOptional.get());
    }

    @Override
    public CustomerDto getCurrentCustomer() {
        UserDto currentUser = userService.getCurrentUser();
        return getCustomerByUserId(currentUser.getId());
    }

    @Override
    public CustomerDto getCustomerByUserId(Integer userId) {

        Optional<CustomerEntity> customerOptional = customerRepository.findByUserId(userId);

        if (customerOptional.isEmpty()) {
            throw new CustomerNotFoundException("Customer was not found");
        }

        return converter.entityToDto(customerOptional.get());
    }

    @Override
    @Transactional // all or nothing: user, address, cart and customer
    public CustomerDto addCustomer(RegistrationForm form) {

        UserDto user = form.getUser();
        AddressDto address = form.getAddress();
        CustomerDto customerDto = form.getCustomer();

        CartDto cartDto = new CartDto();
        cartDto.setPrice(0d);

        Optional<CustomerEntity> customerEntityOptional = customerRepository.findByPhone(customerDto.getCustomerPhone());

        if (customerEntityOptional.isPresent()) {
            throw new DuplicateFoundException("Customer with phone " + customerDto.getCustomerPhone() + " already exist");
        }

        UserDto storedUser  = userService.addUser(user);
        AddressDto storedAddress  = addressService.addAddress(address);
        CartDto storedCart = cartService.addCart(cartDto);

        //getCustomerById(customerDto.getId());

        customerDto.setUserId(storedUser.getId());
        customerDto.setAddressId(storedAddress.getId());
        customerDto.setCartId(storedCart.getId());

        CustomerEntity customerEntity = converter.dtoToEntity(customerDto);
        CustomerEntity customerEntitySaved = customerRepository.save(customerEntity);

        return converter.entityToDto(customerEntitySaved);
    }

    @Override
    public CustomerDto updateCustomer(Integer customerId, CustomerDto customerDto) {

        // Make sure the customerId belongs to the current customer
        if (!Objects.equals(getCurrentCustomer().getId(), customerId)) {
            throw new InstanceNotFoundException("Customer with id " + customerId + " was not found");
        }

        // Is the phone already used by SOMEONE ELSE?
        Optional<CustomerEntity> phoneOwner = customerRepository.findByPhone(customerDto.getCustomerPhone());

        if (phoneOwner.isPresent() && !Objects.equals(phoneOwner.get().getId(), customerId)) {
            throw new DuplicateFoundException("Customer with phone " + customerDto.getCustomerPhone() + " already exist");
        }

        // Load the existing entity, so address, user and cart are preserved
        CustomerEntity customerEntity = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer was not found"));

        // Copy only the allowed field
        customerEntity.setCustomerPhone(customerDto.getCustomerPhone());

        return converter.entityToDto(customerRepository.save(customerEntity));
    }

    @Override
    public void deleteCustomerById(Integer customerId) {
        getCustomerById(customerId);
        customerRepository.deleteById(customerId);

    }

    @Override
    public void deactivateCustomerById(Integer customerId) {

        CustomerDto customerDto = getCustomerById(customerId);

        Integer userId = customerDto.getUserId();
        userService.deactivateUserById(userId);

    }

    @Override
    public void activateCustomerById(Integer customerId) {
        CustomerDto customerDto = getCustomerById(customerId);

        Integer userId = customerDto.getUserId();
        userService.activateUserById(userId);

    }
}
