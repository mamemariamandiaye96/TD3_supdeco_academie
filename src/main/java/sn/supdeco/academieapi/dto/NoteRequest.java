package sn.supdeco.academieapi.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record NoteRequest(
        @NotNull(message = "La note est obligatoire")
        @DecimalMin(value = "0.0", message = "La note minimale est 0")
        @DecimalMax(value = "20.0", message = "La note maximale est 20")
        BigDecimal note
) {}
