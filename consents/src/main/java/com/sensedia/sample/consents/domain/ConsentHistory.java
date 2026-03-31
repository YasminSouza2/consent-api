package com.sensedia.sample.consents.domain;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "consent_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsentHistory {

	@Id
	private String id;
	private String consentId;
	private ConsentAction action;
	private ConsentStatus previousStatus;
	private ConsentStatus newStatus;
	private LocalDateTime previousExpiration;
	private LocalDateTime newExpiration;
	private LocalDateTime timestamp;

}
