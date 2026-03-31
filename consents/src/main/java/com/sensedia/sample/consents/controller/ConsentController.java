package com.sensedia.sample.consents.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sensedia.sample.consents.dto.ConsentResponseDTO;
import com.sensedia.sample.consents.dto.CreateConsentRequestDTO;
import com.sensedia.sample.consents.dto.UpdateConsentRequestDTO;
import com.sensedia.sample.consents.service.ConsentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/consents", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ConsentController {

	private final ConsentService consentService;

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ConsentResponseDTO> create(@Valid @RequestBody CreateConsentRequestDTO request) {
		var body = consentService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@GetMapping
	public ResponseEntity<List<ConsentResponseDTO>> findAll() {
		return ResponseEntity.ok(consentService.findAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ConsentResponseDTO> findById(@PathVariable UUID id) {
		return ResponseEntity.ok(consentService.findById(id));
	}

	@PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ConsentResponseDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateConsentRequestDTO request) {
		return ResponseEntity.ok(consentService.update(id, request));
	}

	@PatchMapping("/{id}/revoke")
	public ResponseEntity<ConsentResponseDTO> revoke(@PathVariable UUID id) {
		return ResponseEntity.ok(consentService.revoke(id));
	}

}
