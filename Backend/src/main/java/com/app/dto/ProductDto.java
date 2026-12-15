package com.app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
    private Long id;

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String image;

    @DecimalMin(value = "0.0", inclusive = false, message = "Rating must be positive")
    @Max(value = 5, message = "Rating cannot exceed 5")
    private Double rating;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
    private Double price;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @Size(max = 50, message = "Flavor must not exceed 50 characters")
    private String flavor;

    @Min(value = 0, message = "Stock cannot be negative")
    private int stock;

    // Helper method to convert from Entity
    public static ProductDto fromEntity(com.app.entities.Product product) {
        if (product == null) return null;
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .image(product.getImage())
                .rating(product.getRating())
                .price(product.getPrice())
                .description(product.getDescription())
                .flavor(product.getFlavor())
                .stock(product.getStock())
                .build();
    }

    // Helper method to convert to Entity
    public com.app.entities.Product toEntity() {
        com.app.entities.Product product = new com.app.entities.Product();
        product.setId(this.id);
        product.setName(this.name);
        product.setImage(this.image);
        product.setRating(this.rating);
        product.setPrice(this.price);
        product.setDescription(this.description);
        product.setFlavor(this.flavor);
        product.setStock(this.stock);
        return product;
    }
}