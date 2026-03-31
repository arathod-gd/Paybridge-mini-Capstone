package org.paybridge.rawiso;

import org.paybridge.model.Transaction;

import java.math.BigDecimal;
import java.util.Map;

public class RawIso8583TransactionMapper {
    public Transaction toTransaction(RawIso8583Message message) {
        Map<Integer, String> fields = message.getFields();
        Transaction transaction = new Transaction();
        transaction.setTransactionRef(firstNonBlank(fields.get(11), fields.get(37)));
        transaction.setAmount(parseAmount(fields.get(4)));
        transaction.setCurrency(mapCurrency(fields.get(49)));
        transaction.setStatus(mapStatus(fields.get(39)));
        return transaction;
    }

    private BigDecimal parseAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.isBlank()) {
            return null;
        }
        if (!rawAmount.chars().allMatch(Character::isDigit)) {
            return null;
        }
        return new BigDecimal(rawAmount).movePointLeft(2);
    }

    private String mapCurrency(String currencyCode) {
        if (currencyCode == null || currencyCode.isBlank()) {
            return null;
        }
        return switch (currencyCode) {
            case "356" -> "INR";
            case "840" -> "USD";
            case "978" -> "EUR";
            default -> currencyCode;
        };
    }

    private String mapStatus(String responseCode) {
        if (responseCode == null || responseCode.isBlank()) {
            return null;
        }
        return switch (responseCode) {
            case "00" -> "APPROVED";
            case "05" -> "DO_NOT_HONOR";
            case "12" -> "INVALID_TRANSACTION";
            case "14" -> "INVALID_CARD";
            case "51" -> "INSUFFICIENT_FUNDS";
            case "91" -> "ISSUER_UNAVAILABLE";
            default -> responseCode;
        };
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
