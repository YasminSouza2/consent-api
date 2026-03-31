package com.sensedia.sample.consents.service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.sensedia.sample.consents.domain.ConsentAction;
import com.sensedia.sample.consents.domain.ConsentHistory;
import com.sensedia.sample.consents.domain.ConsentStatus;
import com.sensedia.sample.consents.repository.ConsentHistoryRepository;

@Service
public class ConsentHistoryService {

	private final ConsentHistoryRepository consentHistoryRepository;

	public ConsentHistoryService(ConsentHistoryRepository consentHistoryRepository) {
		this.consentHistoryRepository = consentHistoryRepository;
	}

	public void recordCreated(String consentId, ConsentStatus newStatus) {
		persistStatusChange(consentId, ConsentAction.CREATED, null, newStatus);
	}

	public void recordUpdated(String consentId, LocalDateTime previousExpiration, LocalDateTime newExpiration) {
		if (Objects.equals(previousExpiration, newExpiration)) {
			return;
		}
		var entry = new ConsentHistory(UUID.randomUUID().toString(), consentId, ConsentAction.UPDATED, null, null,
				previousExpiration, newExpiration, LocalDateTime.now());
		consentHistoryRepository.save(entry);
	}

	public void recordRevoked(String consentId, ConsentStatus previousStatus) {
		persistStatusChange(consentId, ConsentAction.REVOKED, previousStatus, ConsentStatus.REVOKED);
	}

	private void persistStatusChange(String consentId, ConsentAction action, ConsentStatus previousStatus,
			ConsentStatus newStatus) {
		var entry = new ConsentHistory(UUID.randomUUID().toString(), consentId, action, previousStatus, newStatus, null,
				null, LocalDateTime.now());
		consentHistoryRepository.save(entry);
	}

}
