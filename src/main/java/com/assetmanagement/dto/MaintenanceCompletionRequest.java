
package com.assetmanagement.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MaintenanceCompletionRequest(

        @NotBlank
        @Size(max = 150)
        String technician,

        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal cost

) {
}
