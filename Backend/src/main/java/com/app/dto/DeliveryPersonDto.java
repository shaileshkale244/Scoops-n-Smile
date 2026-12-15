package com.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.app.entities.Delivery_Person;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryPersonDto {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Size(max = 15, message = "Phone must not exceed 15 characters")
    private String phone;

    @Size(max = 100, message = "Vehicle details must not exceed 100 characters")
    private String vehDetails;

    // Convert DTO to Entity
    public Delivery_Person toEntity() {
        Delivery_Person entity = new Delivery_Person();
        entity.setId(this.id);
        entity.setName(this.name);
        entity.setEmail(this.email);
        entity.setPassword(this.password); // Should be encoded before saving
        entity.setPhone(this.phone);
        entity.setVehDetails(this.vehDetails);
        return entity;
    }

    // Convert Entity to DTO
    public static DeliveryPersonDto fromEntity(Delivery_Person entity) {
        return DeliveryPersonDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .vehDetails(entity.getVehDetails())
                .build();
    }
}