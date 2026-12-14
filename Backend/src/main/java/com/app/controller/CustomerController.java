package com.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.dto.AuthResponse;
import com.app.entities.Customer;
import com.app.security.JwtUtil;
import com.app.security.UnifiedUserDetailsService;
import com.app.service.CustomerService;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UnifiedUserDetailsService userDetailsService;

    @GetMapping
    public ResponseEntity<?> listAllCustomers() {
        try {
            List<Customer> allCustomers = customerService.getAllCustomers();
            return ResponseEntity.status(HttpStatus.OK).body(allCustomers);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/byId/{customerId}")
    public ResponseEntity<?> customerById(@PathVariable Long customerId) {
        try {
            Customer customerById = customerService.getCustomerById(customerId);
            return ResponseEntity.status(HttpStatus.OK).body(customerById);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/byEmail/{email}")
    public ResponseEntity<?> customerByEmail(@PathVariable String email) {
        try {
            Customer customerByEmail = customerService.getCustomerByEmail(email);
            return ResponseEntity.status(HttpStatus.OK).body(customerByEmail);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> addCustomer(@Validated @RequestBody Customer customer) {
        try {
            Customer newCustomer = customerService.addNewCustomer(customer);

            // Generate JWT token for the new customer
            var userDetails = userDetailsService.loadUserByUsername(newCustomer.getEmail());
            String token = jwtUtil.generateToken(userDetails);

            // Return token along with user info
            return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(
                token,
                newCustomer.getEmail(),
                "ROLE_CUSTOMER",
                newCustomer.getName(),
                newCustomer.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{cid}")
    public ResponseEntity<?> editCustomer(@PathVariable Long cid, @Validated @RequestBody Customer customer) {
        try {
            Customer updateCustomer = customerService.updateCustomer(cid, customer);
            return ResponseEntity.status(HttpStatus.OK).body(updateCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<?> removeCustomer(@PathVariable Long customerId) {
        try {
            String deleteCustomer = customerService.deleteCustomer(customerId);
            return ResponseEntity.status(HttpStatus.OK).body(deleteCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}