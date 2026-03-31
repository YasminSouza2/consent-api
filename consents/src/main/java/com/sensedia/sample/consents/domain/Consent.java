package com.sensedia.sample.consents.domain;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "consents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Consent {

	@Id
	private String id;
	private String cpf;
	private ConsentStatus status;
	private LocalDateTime creationDate;
	private LocalDateTime expirationDate;

}
