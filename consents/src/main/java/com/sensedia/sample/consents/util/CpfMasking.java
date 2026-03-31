package com.sensedia.sample.consents.util;

public final class CpfMasking {

	private CpfMasking() {
	}

	/**
	 * Mascaramento mínimo para exibição de CPF (últimos 2 dígitos visíveis).
	 */
	public static String maskCpf(String cpf) {
		if (cpf == null || cpf.length() < 4) {
			return "****";
		}
		return "***" + cpf.substring(cpf.length() - 2);
	}

}
