package ua.cursework.util;

import java.math.BigDecimal;

/** Перевіряє те, що ввів користувач. */
public class Validator {

    private static final BigDecimal MAX_MONEY = new BigDecimal("99999.99");

    public static int number(String text, String field, int max) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value >= 1 && value <= max) {
                return value;
            }
        } catch (NumberFormatException e) {
            // нижче покажемо зрозуміле повідомлення
        }
        throw new IllegalArgumentException(field + ": введіть ціле число від 1 до " + max);
    }

    public static String text(String text, String field, int maxLength, boolean required) {
        String value = text == null ? "" : text.trim();
        if (required && value.isEmpty()) {
            throw new IllegalArgumentException(field + ": поле не може бути порожнім");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(field + ": не більше " + maxLength + " символів");
        }
        return value.isEmpty() ? null : value;
    }

    public static BigDecimal money(String text, String field, boolean required) {
        String value = text.trim().replace(',', '.');
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException(field + ": поле не може бути порожнім");
            }
            return null;
        }
        BigDecimal result;
        try {
            result = new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + ": введіть число");
        }
        if (result.signum() < 0 || result.compareTo(MAX_MONEY) > 0
                || result.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    field + ": від 0 до 99999.99, не більше 2 знаків після коми");
        }
        return result;
    }
}