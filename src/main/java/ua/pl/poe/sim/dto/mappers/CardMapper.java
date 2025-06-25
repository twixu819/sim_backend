package ua.pl.poe.sim.dto.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.pl.poe.sim.dto.CardDTO;
import ua.pl.poe.sim.entity.Card;

@Mapper(componentModel = "spring")
public interface CardMapper {
    @Mapping(target = "tariffName", source = "tariff.tariffName")
    @Mapping(target = "tariffId", source = "tariff.id")
    @Mapping(target = "tariffCurrentPrice", source = "tariff.currentPrice")
    @Mapping(target = "operatorName", source = "operator.operatorName")
    @Mapping(target = "operatorId", source = "operator.id")
    @Mapping(target = "cardId", source = "id")
    @Mapping(target = "cardStatusId", source = "status.id")
    @Mapping(target = "cardStatusName", source = "status.statusName")
    CardDTO cardToCardDTO(Card card);

    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "contractNumber", ignore = true)
    @Mapping(source = "tariffName", target = "tariff.tariffName")
    @Mapping(source = "tariffId", target = "tariff.id")
    @Mapping(source = "tariffCurrentPrice", target = "tariff.currentPrice")
    @Mapping(source = "operatorName", target = "operator.operatorName")
    @Mapping(source = "operatorId", target = "operator.id")
    @Mapping(source = "cardId", target = "id")
    @Mapping(source = "cardStatusId", target = "status.id")
    @Mapping(source = "cardStatusName", target = "status.statusName")
    Card cardDTOToCard(CardDTO cardDTO);
}
