package com.sensedia.sample.consents.util;

import java.time.LocalDateTime;

import com.sensedia.sample.consents.domain.ConsentStatus;

public final class ConsentEffectiveStatus {

	private ConsentEffectiveStatus() {
	}

	public static ConsentStatus resolve(ConsentStatus storedStatus, LocalDateTime expirationDate,
			LocalDateTime referenceInstant) {
		if (storedStatus == ConsentStatus.REVOKED) {
			return ConsentStatus.REVOKED;
		}
		if (expirationDate != null && expirationDate.isBefore(referenceInstant)) {
			return ConsentStatus.EXPIRED;
		}
		return storedStatus;
	}

}
