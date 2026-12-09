package ua.pl.poe.sim.entity.dictionary;

import lombok.Getter;

@Getter
public enum CardStatusEnum {
    NEW("Нова картка", 1),
    ACTIVATED("Активована", 2),
    IS_USED("Використовується", 3),
    RESERVED("Зарезервована", 4),
    BLOCKED("Заблокована", 5),
    DEACTIVATED("Деактивована", 6),
    UNDEFINED("Невідомо", 7);

    private final String statusName;
    private final int id;

    CardStatusEnum(String statusName, int id) {
        this.statusName = statusName;
        this.id = id;
    }
}
