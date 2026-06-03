package me.epay.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransferRequest {
    @NotBlank String sourceAccountNumber;
    @NotBlank String destinationAccountNumber;
    @NotNull @Min(1) BigDecimal amount;
}