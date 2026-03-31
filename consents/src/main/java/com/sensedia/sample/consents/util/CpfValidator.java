package com.sensedia.sample.consents.util;

public final class CpfValidator {

    private CpfValidator() {}

    public static boolean isValid(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")) return false;

        // evita CPFs tipo 11111111111
        if (cpf.chars().distinct().count() == 1) return false;

        int sum1 = 0;
        for (int i = 0; i < 9; i++) {
            sum1 += (cpf.charAt(i) - '0') * (10 - i);
        }

        int digit1 = 11 - (sum1 % 11);
        digit1 = (digit1 >= 10) ? 0 : digit1;

        int sum2 = 0;
        for (int i = 0; i < 10; i++) {
            sum2 += (cpf.charAt(i) - '0') * (11 - i);
        }

        int digit2 = 11 - (sum2 % 11);
        digit2 = (digit2 >= 10) ? 0 : digit2;

        return digit1 == (cpf.charAt(9) - '0') &&
               digit2 == (cpf.charAt(10) - '0');
    }
}
