package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.dto.ApiResponse;
import com.app.dto.AuthRequest;
import com.app.dto.AuthResponse;
import com.app.security.JwtUtil;
import com.app.security.UnifiedUserDetailsService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UnifiedUserDetailsService userDetailsService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> createAuthenticationToken(@Validated @RequestBody AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid credentials"));
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getEmail());
        final String jwt = jwtUtil.generateToken(userDetails);
        String authority = userDetails.getAuthorities().stream().findFirst().get().getAuthority();

        // Extract user info based on type
        String name = "";
        Long id = null;
        if (userDetails instanceof com.app.entities.Customer customer) {
            name = customer.getName();
            id = customer.getId();
        } else if (userDetails instanceof com.app.entities.Admin admin) {
            name = admin.getUsername();
            id = admin.getId();
        } else if (userDetails instanceof com.app.entities.Delivery_Person delivery) {
            name = delivery.getName();
            id = delivery.getId();
        }

        AuthResponse authResponse = new AuthResponse(jwt, userDetails.getUsername(), authority, name, id);
        return ResponseEntity.ok(ApiResponse.success(authResponse, "Login successful"));
    }
}