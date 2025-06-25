package ua.pl.poe.sim.logging;

import lombok.Getter;
import ua.pl.poe.sim.entity.dictionary.CardStatusEnum;

@Getter
public enum BusinessEventEnum {
    CREATE(1, "Створення картки", CardStatusEnum.NEW),
    RELEASE(2, "Видача картки", CardStatusEnum.UNDEFINED),
    ACTIVATE(3, "Активація картки", CardStatusEnum.ACTIVATED),
    TRANSFER(4, "Передача картки", CardStatusEnum.UNDEFINED),
    RETURN(5, "Повернення картки", CardStatusEnum.UNDEFINED),
    INSTALL(6, "Встановлення картки", CardStatusEnum.IS_USED),
    REMOVE(7, "Зняття картки", CardStatusEnum.UNDEFINED),
    BLOCK(8, "Блокування картки", CardStatusEnum.BLOCKED),
    UNBLOCK(9, "Розблокування картки", CardStatusEnum.UNDEFINED),
    RESERVE(10, "Резервування картки", CardStatusEnum.UNDEFINED),
    NUMBER_CHANGE(11, "Зміна номера картки", CardStatusEnum.UNDEFINED),
    PHONE_CHANGE(12, "Зміна номера телефона", CardStatusEnum.UNDEFINED),
    TARIFF_CHANGE(13, "Зміна тарифу", CardStatusEnum.UNDEFINED),
    IP_CHANGE(14, "Зміна IP адреси", CardStatusEnum.UNDEFINED),
    DEACTIVATE(15, "Деактивація картки", CardStatusEnum.DEACTIVATED);

    private final int id;
    private final String definition;
    private final CardStatusEnum cardStatus;

    BusinessEventEnum(Integer id, String definition, CardStatusEnum cardStatus) {
        this.id = id;
        this.definition = definition;
        this.cardStatus = cardStatus;
    }
}
