package ua.pl.poe.sim;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.pl.poe.sim.service.validation.CardValidator;

import static org.junit.jupiter.api.Assertions.*;

class CardValidatorTest {

    private final CardValidator validator = new CardValidator();

    @Test
    @DisplayName("UA номер в международном формате +380... должен быть валидным")
    void isPhoneNumberValid_validUaInternationalNumber_returnsTrue() {
        assertTrue(validator.isPhoneNumberValid("+380501234567"));
    }

    @Test
    @DisplayName("UA номер с пробелами/разделителями должен быть валидным (libphonenumber нормально парсит форматирование)")
    void isPhoneNumberValid_validUaFormattedNumber_returnsTrue() {
        assertTrue(validator.isPhoneNumberValid("+38 (050) 123-45-67"));
    }

    @Test
    @DisplayName("UA номер без префикса страны должен быть валидным)")
    void isPhoneNumberValid_validUaShortNumber_returnsTrue() {
        assertTrue(validator.isPhoneNumberValid("0936044567"));
    }

    @Test
    @DisplayName("UA номер с некоректным кодом оператора должен вернуть false")
    void isPhoneNumberValid_incorrectOperatorCode_returnsFalse() {
        assertFalse(validator.isPhoneNumberValid("0116044567"));
    }

    @Test
    @DisplayName("Явно невалидная строка должна вернуть false (ошибка парсинга)")
    void isPhoneNumberValid_garbageString_returnsFalse() {
        assertFalse(validator.isPhoneNumberValid("not a phone"));
    }

    @Test
    @DisplayName("Пустая строка должна вернуть false")
    void isPhoneNumberValid_empty_returnsFalse() {
        assertFalse(validator.isPhoneNumberValid(""));
    }

    @Test
    @DisplayName("Слишком короткий номер должен вернуть false")
    void isPhoneNumberValid_tooShort_returnsFalse() {
        assertFalse(validator.isPhoneNumberValid("+38050"));
    }

    @Test
    @DisplayName("Номер не в формате UA при регионе UA должен вернуть false")
    void isPhoneNumberValid_nonUaNumberWithUaRegion_returnsFalse() {
        assertFalse(validator.isPhoneNumberValid("+12025550123")); // US
    }

    @Test
    @DisplayName("IP: null -> false")
    void isIpAddressValid_null_returnsFalse() {
        assertFalse(validator.isIpAddressValid(null));
    }

    @Test
    @DisplayName("IP: валидный IPv4 (127.0.0.1) -> true")
    void isIpAddressValid_validIpv4Loopback_returnsTrue() {
        assertTrue(validator.isIpAddressValid("127.0.0.1"));
    }

    @Test
    @DisplayName("IP: валидный IPv6 (::1) -> true")
    void isIpAddressValid_validIpv6Loopback_returnsTrue() {
        assertTrue(validator.isIpAddressValid("::1"));
    }

    @Test
    @DisplayName("IP: невалидный IPv4 (999.999.999.999) -> false")
    void isIpAddressValid_invalidIpv4_returnsFalse() {
        assertFalse(validator.isIpAddressValid("999.999.999.999"));
    }

    @Test
    @DisplayName("IP: строка с недопустимыми символами (не может быть хостом) -> false")
    void isIpAddressValid_invalidHostLikeString_returnsFalse() {
        assertFalse(validator.isIpAddressValid("bad_host_name_###"));
    }

    @Test
    @DisplayName("Card number: null -> false")
    void isCardNumberValid_null_returnsFalse() {
        assertFalse(validator.isCardNumberValid(null));
    }

    @Test
    @DisplayName("Card number: валидный номер (89380 + 13 цифр) -> true")
    void isCardNumberValid_validPrefixAnd13Digits_returnsTrue() {
        assertTrue(validator.isCardNumberValid("893801234567890123"));
    }

    @Test
    @DisplayName("Card number: валидный номер (89380 + 14 цифр) -> true")
    void isCardNumberValid_validPrefixAnd14Digits_returnsTrue() {
        assertTrue(validator.isCardNumberValid("8938012345678901234"));
    }

    @Test
    @DisplayName("Card number: неверный префикс -> false")
    void isCardNumberValid_invalidPrefix_returnsFalse() {
        assertFalse(validator.isCardNumberValid("893791234567890123"));
    }

    @Test
    @DisplayName("Card number: слишком короткий (89380 + 12 цифр) -> false")
    void isCardNumberValid_tooShort_returnsFalse() {
        assertFalse(validator.isCardNumberValid("89380123456789012"));
    }

    @Test
    @DisplayName("Card number: слишком длинный (89380 + 15 цифр) -> false")
    void isCardNumberValid_tooLong_returnsFalse() {
        assertFalse(validator.isCardNumberValid("89380123456789012345"));
    }

    @Test
    @DisplayName("Card number: содержит нецифровые символы -> false")
    void isCardNumberValid_containsNonDigits_returnsFalse() {
        assertFalse(validator.isCardNumberValid("89380123456789012A"));
    }

    @Test
    @DisplayName("Carrier: визначення оператора по укр номеру")
    void getCarrierForPhoneNumber_validNumbers_returnsCarrierName() {
        assertEquals("Vodafone", validator.getCarrierForPhoneNumber("0956046757"));
        assertEquals("Kyivstar", validator.getCarrierForPhoneNumber("+380671234567"));
        assertEquals("lifecell", validator.getCarrierForPhoneNumber("0631234567"));
        assertNull(validator.getCarrierForPhoneNumber("invalid"));
    }
}
