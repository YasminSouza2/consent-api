package com.sensedia.sample.consents.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sensedia.sample.consents.domain.Consent;
import com.sensedia.sample.consents.domain.ConsentStatus;
import com.sensedia.sample.consents.dto.ConsentResponseDTO;
import com.sensedia.sample.consents.dto.CreateConsentRequestDTO;
import com.sensedia.sample.consents.dto.UpdateConsentRequestDTO;
import com.sensedia.sample.consents.repository.ConsentRepository;
import com.sensedia.sample.consents.util.ConsentEffectiveStatus;
import com.sensedia.sample.consents.util.CpfMasking;
import com.sensedia.sample.consents.util.CpfValidator;

@Service
public class ConsentService {

	private static final String NOT_FOUND = "Consentimento não encontrado";

	private final ConsentRepository consentRepository;
	private final ConsentHistoryService consentHistoryService;

	public ConsentService(ConsentRepository consentRepository, ConsentHistoryService consentHistoryService) {
		this.consentRepository = consentRepository;
		this.consentHistoryService = consentHistoryService;
	}

	public ConsentResponseDTO create(CreateConsentRequestDTO request) {
		var id = UUID.randomUUID().toString();
		var now = LocalDateTime.now();
		var expiration = request.expirationDate();
		if (expiration != null && expiration.isBefore(now)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"A data de expiração não pode ser anterior à data atual");
		}
		if (!CpfValidator.isValid(request.cpf())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
		}
		var stored = new Consent(id, request.cpf(), ConsentStatus.ACTIVE, now, expiration);
		var saved = consentRepository.save(stored);
		consentHistoryService.recordCreated(saved.getId(), saved.getStatus());
		return toResponse(saved);
	}

	public List<ConsentResponseDTO> findAll() {
		var entities = consentRepository.findAllByOrderByCreationDateDesc();
		var responses = new ArrayList<ConsentResponseDTO>(entities.size());
		for (Consent consent : entities) {
			responses.add(toResponse(consent));
		}
		return List.copyOf(responses);
	}

	public ConsentResponseDTO findById(UUID id) {
		var found = consentRepository.findById(id.toString());
		if (found.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND);
		}
		return toResponse(found.get());
	}

	public ConsentResponseDTO update(UUID id, UpdateConsentRequestDTO request) {
		var found = consentRepository.findById(id.toString());
		if (found.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND);
		}
		var current = found.get();
		if (request.status() != null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Status não pode ser alterado por este endpoint");
		}
		var newExpiration = request.expirationDate() != null
				? request.expirationDate()
				: current.getExpirationDate();
		var now = LocalDateTime.now();
		if (newExpiration != null && newExpiration.isBefore(now)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"A data de expiração não pode ser anterior à data atual");
		}
		var previousExpiration = current.getExpirationDate();
		current.setExpirationDate(newExpiration);
		var saved = consentRepository.save(current);
		consentHistoryService.recordUpdated(saved.getId(), previousExpiration, newExpiration);
		return toResponse(saved);
	}

	public ConsentResponseDTO revoke(UUID id) {
		var found = consentRepository.findById(id.toString());
		if (found.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND);
		}
		var current = found.get();
		if (current.getStatus() == ConsentStatus.REVOKED) {
			return toResponse(current);
		}
		var previousStatus = current.getStatus();
		current.setStatus(ConsentStatus.REVOKED);
		var saved = consentRepository.save(current);
		consentHistoryService.recordRevoked(saved.getId(), previousStatus);
		return toResponse(saved);
	}

	private ConsentResponseDTO toResponse(Consent consent) {
		var now = LocalDateTime.now();
		return new ConsentResponseDTO(UUID.fromString(consent.getId()), CpfMasking.maskCpf(consent.getCpf()),
				ConsentEffectiveStatus.resolve(consent.getStatus(), consent.getExpirationDate(), now),
				consent.getCreationDate(), consent.getExpirationDate());
	}

}
