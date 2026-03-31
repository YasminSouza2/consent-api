package com.sensedia.sample.consents.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.sensedia.sample.consents.domain.Consent;
import com.sensedia.sample.consents.domain.ConsentStatus;
import com.sensedia.sample.consents.dto.CreateConsentRequestDTO;
import com.sensedia.sample.consents.dto.UpdateConsentRequestDTO;
import com.sensedia.sample.consents.repository.ConsentRepository;

@ExtendWith(MockitoExtension.class)
class ConsentServiceTest {

	private static final String VALID_CPF = "52998224725";

	@Mock
	private ConsentRepository consentRepository;

	@Mock
	private ConsentHistoryService consentHistoryService;

	@InjectMocks
	private ConsentService consentService;

	@Test
	void create_comCpfEDataValidos_salvaComStatusActiveEGeraId() {
		when(consentRepository.save(any(Consent.class))).thenAnswer(invocation -> invocation.getArgument(0));
		var expiration = LocalDateTime.now().plusYears(1);
		var request = new CreateConsentRequestDTO(VALID_CPF, expiration);

		var response = consentService.create(request);

		var captor = ArgumentCaptor.forClass(Consent.class);
		verify(consentRepository).save(captor.capture());
		var saved = captor.getValue();
		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getStatus()).isEqualTo(ConsentStatus.ACTIVE);
		assertThat(saved.getCpf()).isEqualTo(VALID_CPF);

		assertThat(response.id()).isEqualTo(UUID.fromString(saved.getId()));
		assertThat(response.status()).isEqualTo(ConsentStatus.ACTIVE);
		verify(consentHistoryService).recordCreated(eq(saved.getId()), eq(ConsentStatus.ACTIVE));
	}

	@Test
	void create_comCpfInvalido_lanca400() {
		var request = new CreateConsentRequestDTO("11111111111", null);

		assertThatThrownBy(() -> consentService.create(request))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
						.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	@Test
	void create_comDataExpiracaoNoPassado_lanca400() {
		var request = new CreateConsentRequestDTO(VALID_CPF, LocalDateTime.now().minusDays(1));

		assertThatThrownBy(() -> consentService.create(request))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
						.isEqualTo(HttpStatus.BAD_REQUEST));
	}

	@Test
	void findById_quandoNaoExiste_lanca404() {
		var id = UUID.randomUUID();
		when(consentRepository.findById(id.toString())).thenReturn(Optional.empty());

		assertThatThrownBy(() -> consentService.findById(id))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
						.isEqualTo(HttpStatus.NOT_FOUND));
	}

	@Test
	void update_comStatusDiferenteDoAtual_lanca400ComMensagem() {
		var id = UUID.randomUUID();
		var consent = new Consent(id.toString(), VALID_CPF, ConsentStatus.ACTIVE, LocalDateTime.now().minusDays(1),
				null);
		when(consentRepository.findById(id.toString())).thenReturn(Optional.of(consent));
		var request = new UpdateConsentRequestDTO(ConsentStatus.REVOKED, null);

		assertThatThrownBy(() -> consentService.update(id, request))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(ex -> {
					var rse = (ResponseStatusException) ex;
					assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
					assertThat(rse.getReason()).isEqualTo("Status não pode ser alterado por este endpoint");
				});
	}

	@Test
	void revoke_alteraStatusParaRevoked() {
		when(consentRepository.save(any(Consent.class))).thenAnswer(invocation -> invocation.getArgument(0));
		var id = UUID.randomUUID();
		var consent = new Consent(id.toString(), VALID_CPF, ConsentStatus.ACTIVE, LocalDateTime.now().minusDays(1),
				null);
		when(consentRepository.findById(id.toString())).thenReturn(Optional.of(consent));

		var response = consentService.revoke(id);

		assertThat(response.status()).isEqualTo(ConsentStatus.REVOKED);
		verify(consentRepository).save(consent);
		verify(consentHistoryService).recordRevoked(eq(id.toString()), eq(ConsentStatus.ACTIVE));
	}

}
