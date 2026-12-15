package com.app.controller;

import java.util.List;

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
import com.app.dto.AuthResponse;
import com.app.dto.DeliveryPersonDto;
import com.app.dto.PageResponse;
import com.app.security.JwtUtil;
import com.app.security.UnifiedUserDetailsService;
import com.app.service.DeliveryPersonService;

@RestController
@RequestMapping("/api/v1/delivery_person")
public class DeliveryPersonController {

    @Autowired
    private DeliveryPersonService deliveryPersonService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UnifiedUserDetailsService userDetailsService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DeliveryPersonDto>>> listAllDeliveryPerson(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<DeliveryPersonDto> deliveryPersons = deliveryPersonService.getAllDeliveryPersons(pageable);
        return ResponseEntity.ok(ApiResponse.success(deliveryPersons));
    }

    @GetMapping("/{deliveryPersonId}")
    public ResponseEntity<ApiResponse<DeliveryPersonDto>> deliveryPersonById(@PathVariable Long deliveryPersonId) {
        try {
            DeliveryPersonDto deliverypersonById = deliveryPersonService.getDeliverypersonById(deliveryPersonId);
            return ResponseEntity.ok(ApiResponse.success(deliverypersonById));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AuthResponse>> addDeliveryPerson(@Validated @RequestBody DeliveryPersonDto deliveryPersonDto) {
        try {
            DeliveryPersonDto newDeliveryperson = deliveryPersonService.addNewDeliveryperson(deliveryPersonDto);

            // Generate JWT token for the new delivery person
            var userDetails = userDetailsService.loadUserByUsername(newDeliveryperson.getEmail());
            String token = jwtUtil.generateToken(userDetails);

            AuthResponse authResponse = new AuthResponse(
                token,
                newDeliveryperson.getEmail(),
                "ROLE_DELIVERY",
                newDeliveryperson.getName(),
                newDeliveryperson.getId()
            );

            return ResponseEntity
                    .status(201)
                    .body(ApiResponse.created(authResponse, "Delivery person created successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{did}")
    public ResponseEntity<ApiResponse<DeliveryPersonDto>> editDeliveryPerson(@PathVariable Long did, @Validated @RequestBody DeliveryPersonDto deliveryPersonDto) {
        try {
            DeliveryPersonDto editDeliveryperson = deliveryPersonService.updateDeliveryperson(did, deliveryPersonDto);
            return ResponseEntity.ok(ApiResponse.success(editDeliveryperson, "Delivery person updated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{deliveryPersonId}")
    public ResponseEntity<ApiResponse<String>> removeDeliveryPerson(@PathVariable Long deliveryPersonId) {
        try {
            String message = deliveryPersonService.deleteDeliveryperson(deliveryPersonId);
            return ResponseEntity.ok(ApiResponse.success(message, "Delivery person deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}