package com.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.app.entities.Admin;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDto {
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

    // Convert DTO to Entity
    public Admin toEntity() {
        Admin entity = new Admin();
        entity.setId(this.id);
        entity.setUsername(this.name);
        entity.setEmail(this.email);
        entity.setPassword(this.password); // Should be encoded before saving
        return entity;
    }

    // Convert Entity to DTO
    public static AdminDto fromEntity(Admin entity) {
        return AdminDto.builder()
                .id(entity.getId())
                .name(entity.getUsername())
                .email(entity.getEmail())
                .build();
    }
}