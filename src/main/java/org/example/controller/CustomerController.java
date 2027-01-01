package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.CustomerDto;
import org.example.dto.RegistrationForm;
import org.example.exception.exceptions.DataNotValidatedException;
import org.example.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/customer")
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    @PreAuthorize(value = "hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<CustomerDto>> getAllCustomers() {
        return new ResponseEntity<>(customerService.getAllCustomers(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    @PreAuthorize(value = "hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable("id") Integer customerId) {
        return new ResponseEntity<>(customerService.getCustomerById(customerId), HttpStatus.OK);
    }

    @PostMapping(value = "/register")
    public ResponseEntity<CustomerDto> addNewCustomer(@RequestBody @Valid RegistrationForm registrationForm, Errors errors) {
        if (errors.hasErrors()) {
            throw new DataNotValidatedException(errors.getFieldErrors());
        }
        return new ResponseEntity<>(customerService.addCustomer(registrationForm), HttpStatus.CREATED);
    }

    @PutMapping(value = "/{id}")
    @PreAuthorize(value = "hasAuthority('ROLE_USER')")
    public ResponseEntity<CustomerDto> updateCustomer(@PathVariable("id") Integer customerId, @RequestBody @Valid CustomerDto customerDto, Errors errors) {
        if (errors.hasErrors()) {
            throw new DataNotValidatedException(errors.getFieldErrors());
        }
        return new ResponseEntity<>(customerService.updateCustomer(customerId, customerDto), HttpStatus.CREATED);
    }

    @PutMapping(value = "/deactivate/{id}")
    @PreAuthorize(value = "hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> deactivateCustomerById(@PathVariable("id") Integer customerId) {
        customerService.deactivateCustomerById(customerId);
        return new ResponseEntity<>("Customer with id " + customerId + " was successfully deactivated", HttpStatus.OK);
    }

    @PutMapping(value = "/activate/{id}")
    @PreAuthorize(value = "hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> activateCustomerById(@PathVariable("id") Integer customerId) {
        customerService.activateCustomerById(customerId);
        return new ResponseEntity<>("Customer with id " + customerId + " was successfully activated", HttpStatus.OK);
    }

    @DeleteMapping(value = "/{id}")
    @PreAuthorize(value = "hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> deleteCustomerById(@PathVariable("id") Integer customerId) {
        customerService.deleteCustomerById(customerId);
        return new ResponseEntity<>("Customer with id " + customerId + " was successfully deleted", HttpStatus.OK);
    }


}
