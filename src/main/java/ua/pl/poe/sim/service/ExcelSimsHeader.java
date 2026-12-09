package ua.pl.poe.sim.service;

import lombok.Getter;

@Getter
public enum ExcelSimsHeader {
    CARD_NUMBER("ICC", 1),
    PHONE_NUMBER("MSISDN", 2),
    IP_ADDRESS("IP", 3),
    APN_NAME("APN", 4),
    TARIFF("TARIFF", 5),
    OPERATOR("OPERATOR", 6);

    private final String columnName;
    private final int columnIndex;

    ExcelSimsHeader(String columnName, int order) {
        this.columnName = columnName;
        this.columnIndex = order;
    }
}
