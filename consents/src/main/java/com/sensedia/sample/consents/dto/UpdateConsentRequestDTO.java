package com.sensedia.sample.consents.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.sensedia.sample.consents.domain.ConsentStatus;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UpdateConsentRequestDTO(

		ConsentStatus status,

		LocalDateTime expirationDate

) {
}
