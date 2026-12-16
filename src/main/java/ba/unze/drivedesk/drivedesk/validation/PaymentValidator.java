package ba.unze.drivedesk.drivedesk.validation;

import ba.unze.drivedesk.drivedesk.model.Candidate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Bezposredno testabilna validacija uplata koja ne zavisi od JavaFX-a niti baze podataka.
 * Ponasanje je identično one koje je ranije bilo u PaymentControlleru.
 */
public final class PaymentValidator {

    private PaymentValidator() {
    }

    public static BigDecimal parseAmount(String amountText) {
        String normalized = amountText == null ? ""
                : amountText.trim().replace(',', '.');
        if (!normalized.matches("\\d+(\\.\\d{1,2})?")) {
            throw new NumberFormatException("Invalid payment amount");
        }
        return new BigDecimal(normalized).setScale(2, RoundingMode.UNNECESSARY);
    }

    public static String validatePayment(Candidate candidate, String amountText,
                                         LocalDate date, String description) {
        if (candidate == null) {
            return "Odaberite kandidata.";
        }
        BigDecimal amount;
        try {
            amount = parseAmount(amountText);
        } catch (NumberFormatException | ArithmeticException e) {
            return "Unesite ispravan iznos, npr. 250,00.";
        }
        if (amount.signum() <= 0 || amount.precision() - amount.scale() > 8) {
            return "Iznos mora biti veći od nule i najviše 8 cifara prije decimale.";
        }
        if (date == null) {
            return "Odaberite datum uplate.";
        }
        if (date.isAfter(LocalDate.now())) {
            return "Datum uplate ne može biti u budućnosti.";
        }
        if (description != null && description.trim().length() > 255) {
            return "Opis može sadržavati najviše 255 znakova.";
        }
        return null;
    }
}
