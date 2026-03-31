package com.sensedia.sample.consents.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateConsentRequestDTO(

		@NotBlank(message = "CPF é obrigatório")
		@Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos")
		String cpf,

		LocalDateTime expirationDate

) {
}
