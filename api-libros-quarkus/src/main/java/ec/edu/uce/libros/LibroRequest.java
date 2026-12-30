package ec.edu.uce.libros;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record LibroRequest(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Size(max = 120) String autor,
        @NotBlank @Size(max = 30) String isbn,
        @NotNull @Min(1000) @Max(2100) Integer anioPublicacion,
        @NotBlank @Size(max = 60) String genero,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal precio
) {}
