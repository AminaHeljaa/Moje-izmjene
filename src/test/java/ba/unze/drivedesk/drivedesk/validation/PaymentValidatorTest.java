package ba.unze.drivedesk.drivedesk.validation;

import ba.unze.drivedesk.drivedesk.model.Candidate;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PaymentValidatorTest {

    private Candidate candidate() {
        Candidate c = new Candidate();
        c.setCandidateId(1);
        c.setFirstName("Emir");
        c.setLastName("Hadžić");
        c.setJmbg("0000000000001");
        return c;
    }

    @Test
    void shouldAcceptValidPayment() {
        String error = PaymentValidator.validatePayment(
                candidate(), "250,00", LocalDate.now(), "Prva rata");
        assertNull(error);
    }

    @Test
    void shouldRejectNullCandidate() {
        String error = PaymentValidator.validatePayment(null, "250,00", LocalDate.now(), null);
        assertEquals("Odaberite kandidata.", error);
    }

    @Test
    void shouldRejectNonNumericAmount() {
        String error = PaymentValidator.validatePayment(candidate(), "abc", LocalDate.now(), null);
        assertEquals("Unesite ispravan iznos, npr. 250,00.", error);
    }

    @Test
    void shouldRejectZeroAndNegativeAmount() {
        assertNotNull(PaymentValidator.validatePayment(candidate(), "0,00", LocalDate.now(), null));
        assertNotNull(PaymentValidator.validatePayment(candidate(), "-50,00", LocalDate.now(), null));
    }

    @Test
    void shouldAcceptTwoDecimalsAndWholeNumber() {
        assertNull(PaymentValidator.validatePayment(candidate(), "100", LocalDate.now(), null));
        assertNull(PaymentValidator.validatePayment(candidate(), "100,5", LocalDate.now(), null));
        assertNull(PaymentValidator.validatePayment(candidate(), "100,50", LocalDate.now(), null));
    }

    @Test
    void shouldRejectMoreThanTwoDecimals() {
        String error = PaymentValidator.validatePayment(candidate(), "100,123", LocalDate.now(), null);
        assertEquals("Unesite ispravan iznos, npr. 250,00.", error);
    }

    @Test
    void shouldRejectFutureDate() {
        String error = PaymentValidator.validatePayment(candidate(), "10,00",
                LocalDate.now().plusDays(1), null);
        assertEquals("Datum uplate ne može biti u budućnosti.", error);
    }

    @Test
    void shouldAcceptTodayDate() {
        assertNull(PaymentValidator.validatePayment(candidate(), "10,00", LocalDate.now(), null));
    }

    @Test
    void shouldRejectTooLongDescription() {
        String longDesc = new String(new char[256]).replace('\0', 'a');
        String error = PaymentValidator.validatePayment(candidate(), "10,00", LocalDate.now(), longDesc);
        assertEquals("Opis može sadržavati najviše 255 znakova.", error);
    }

    @Test
    void parseAmountShouldNormalizeCommaAndTwoDecimals() {
        assertEquals(new BigDecimal("250.00"), PaymentValidator.parseAmount("250,00"));
        assertEquals(new BigDecimal("100.50"), PaymentValidator.parseAmount("100.5"));
        assertEquals(new BigDecimal("100.00"), PaymentValidator.parseAmount("100"));
    }

    @Test
    void parseAmountShouldRejectInvalid() {
        assertThrows(NumberFormatException.class, () -> PaymentValidator.parseAmount("abc"));
        assertThrows(NumberFormatException.class, () -> PaymentValidator.parseAmount("10,123"));
        assertThrows(NumberFormatException.class, () -> PaymentValidator.parseAmount(""));
    }
}
