package pe.com.scotiabank.mfunds.products.adapters.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank(message = "es obligatorio")
        @Size(max = 10, message = "admite máximo 10 caracteres")
        String code,
    @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "admite máximo 100 caracteres")
        String name,
    @Size(max = 200, message = "admite máximo 200 caracteres")
        String description,
    @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0", message = "debe ser mayor o igual a 0")
        @Digits(integer = 8, fraction = 2, message = "admite máximo 8 enteros y 2 decimales")
        BigDecimal price,
    @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "admite máximo 100 caracteres")
        String category,
    @NotNull(message = "es obligatorio") Boolean state) {}

