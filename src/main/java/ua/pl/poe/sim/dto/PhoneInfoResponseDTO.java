package ua.pl.poe.sim.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PhoneInfoResponseDTO {
    private String rawNumber;
    private boolean valid;
    private String countryCode;
    private String regionCode;
    private String countryName;
    private String e164Format;
    private String internationalFormat;
    private String nationalFormat;
    private String carrier;
    private String numberType;
}
