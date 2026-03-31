package com.sensedia.sample.consents.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sensedia.sample.consents.domain.ConsentStatus;
import com.sensedia.sample.consents.dto.ConsentResponseDTO;
import com.sensedia.sample.consents.dto.CreateConsentRequestDTO;
import com.sensedia.sample.consents.service.ConsentService;
import com.sensedia.sample.consents.util.CpfMasking;

@WebMvcTest(ConsentController.class)
class ConsentControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ConsentService consentService;

	@Test
	void postConsents_jsonValido_retorna201CpfMascaradoEStatusActive() throws Exception {
		var id = UUID.randomUUID();
		var now = LocalDateTime.now();
		when(consentService.create(any(CreateConsentRequestDTO.class))).thenAnswer(invocation -> {
			var req = invocation.getArgument(0, CreateConsentRequestDTO.class);
			return new ConsentResponseDTO(id, CpfMasking.maskCpf(req.cpf()), ConsentStatus.ACTIVE, now,
					req.expirationDate());
		});

		mockMvc.perform(post("/consents").contentType(MediaType.APPLICATION_JSON)
				.content("{\"cpf\":\"52998224725\",\"expirationDate\":\"2030-06-15T10:00:00\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.cpf").value("***25"))
				.andExpect(jsonPath("$.status").value("ACTIVE"));
	}

}
