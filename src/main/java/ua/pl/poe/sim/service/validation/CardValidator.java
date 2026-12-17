package ua.pl.poe.sim.service.validation;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.google.i18n.phonenumbers.PhoneNumberToCarrierMapper;
import java.util.Locale;
import org.springframework.stereotype.Component;
import ua.pl.poe.sim.dto.PhoneInfoResponseDTO;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Component
public class CardValidator {
    PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();

    public boolean isCardNumberValid(String cardNumber) {
        return cardNumber != null && cardNumber.matches("^89380\\d{13,15}$");
    }

    public String getCarrierForPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return null;
        try {
            String normalized = phoneNumber.startsWith("380") ? "+" + phoneNumber : phoneNumber;
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(normalized, "UA");
            PhoneNumberToCarrierMapper carrierMapper = PhoneNumberToCarrierMapper.getInstance();
            String carrier = carrierMapper.getNameForNumber(number, Locale.ENGLISH);
            if ("Kyivstar".equalsIgnoreCase(carrier)) {
                return "Київстар";
            }
            return carrier;
        } catch (NumberParseException e) {
            return null;
        }
    }

    public boolean isIpAddressValid(String ipAddress) {
        if (ipAddress == null) return false;
        try {
            InetAddress.getByName(ipAddress);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    public PhoneInfoResponseDTO inspectPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return PhoneInfoResponseDTO.builder()
                    .rawNumber(phoneNumber)
                    .valid(false)
                    .build();
        }

        try {
            String normalized = phoneNumber.startsWith("380") ? "+" + phoneNumber : phoneNumber;
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(normalized, "UA");

            String carrier = PhoneNumberToCarrierMapper.getInstance()
                    .getNameForNumber(number, Locale.ENGLISH);
            if ("Kyivstar".equalsIgnoreCase(carrier)) {
                carrier = "Київстар";
            }

            String regionCode = phoneNumberUtil.getRegionCodeForNumber(number);
            String countryName = regionCode != null
                    ? new Locale("", regionCode).getDisplayCountry(Locale.forLanguageTag("uk"))
                    : null;

            return PhoneInfoResponseDTO.builder()
                    .rawNumber(phoneNumber)
                    .valid(phoneNumberUtil.isValidNumber(number))
                    .countryCode("+" + number.getCountryCode())
                    .regionCode(regionCode)
                    .countryName(countryName)
                    .e164Format(phoneNumberUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.E164))
                    .internationalFormat(phoneNumberUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL))
                    .nationalFormat(phoneNumberUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.NATIONAL))
                    .carrier(carrier)
                    .numberType(phoneNumberUtil.getNumberType(number).name())
                    .build();
        } catch (NumberParseException e) {
            return PhoneInfoResponseDTO.builder()
                    .rawNumber(phoneNumber)
                    .valid(false)
                    .build();
        }
    }

    public boolean isPhoneNumberValid(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return false;
        }
        try {
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(phoneNumber, "UA");
            return phoneNumberUtil.isValidNumberForRegion(number, "UA");
        } catch (NumberParseException e) {
            return false;
        }
    }

    public String normalizePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return null;
        }
        try {
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(phoneNumber, "UA");
            return phoneNumberUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.E164)
                    .substring(1);
        } catch (NumberParseException e) {
            return phoneNumber;
        }
    }
}
