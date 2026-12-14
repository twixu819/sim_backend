package ua.pl.poe.sim.service.validation;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Component
public class CardValidator {
    PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();

    public boolean isCardNumberValid(String cardNumber) {
        return cardNumber != null && cardNumber.matches("^89380\\d{13,15}$");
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

    public boolean isPhoneNumberValid(String phoneNumber) {
        if (phoneNumber == null) return false;
        try {
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(phoneNumber, "UA");
            return phoneNumberUtil.isValidNumberForRegion(number, "UA");
        } catch (NumberParseException e) {
            return false;
        }
    }
}
