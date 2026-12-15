package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.app.dto.ApiResponse;
import com.app.dto.CustomerDto;
import com.app.dto.PageResponse;
import com.app.security.JwtUtil;
import com.app.security.UnifiedUserDetailsService;
import com.app.service.CustomerService;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UnifiedUserDetailsService userDetailsService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CustomerDto>>> listAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<CustomerDto> customers = customerService.getAllCustomers(pageable);
        return ResponseEntity.ok(ApiResponse.success(customers));
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CustomerDto>> customerById(@PathVariable Long customerId) {
        CustomerDto customer = customerService.getCustomerById(customerId);
        return ResponseEntity.ok(ApiResponse.success(customer));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<CustomerDto>> customerByEmail(@PathVariable String email) {
        CustomerDto customer = customerService.getCustomerByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(customer));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<com.app.dto.AuthResponse>> addCustomer(@Validated @RequestBody com.app.dto.RegisterRequestDto registerRequest) {
        CustomerDto newCustomer = customerService.addNewCustomer(
                CustomerDto.builder()
                        .name(registerRequest.getName())
                        .email(registerRequest.getEmail())
                        .phone(registerRequest.getPhone())
                        .address(registerRequest.getAddress())
                        .build());

        // Generate JWT token for the new customer
        var userDetails = userDetailsService.loadUserByUsername(newCustomer.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        // Return token along with user info
        com.app.dto.AuthResponse authResponse = new com.app.dto.AuthResponse(
                token,
                newCustomer.getEmail(),
                "ROLE_CUSTOMER",
                newCustomer.getName(),
                newCustomer.getId()
        );

        return ResponseEntity
                .status(201)
                .body(ApiResponse.created(authResponse, "Customer registered successfully"));
    }

    @PutMapping("/{cid}")
    public ResponseEntity<ApiResponse<CustomerDto>> editCustomer(@PathVariable Long cid, @Validated @RequestBody CustomerDto customerDto) {
        CustomerDto updatedCustomer = customerService.updateCustomer(cid, customerDto);
        return ResponseEntity.ok(ApiResponse.success(updatedCustomer, "Customer updated successfully"));
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse<String>> removeCustomer(@PathVariable Long customerId) {
        String message = customerService.deleteCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(message, "Customer deleted successfully"));
    }
}