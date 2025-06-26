package ua.pl.poe.sim.dto.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.pl.poe.sim.dto.CardEmissionDTO;
import ua.pl.poe.sim.entity.CardEmission;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CardEmissionMapper {
    @Mapping(target = "phoneNumber", source = "card.phoneNumber")
    @Mapping(target = "operatorName", source = "card.operator.operatorName")
    @Mapping(target = "operatorId", source = "card.operator.id")
    @Mapping(target = "ipAddress", source = "card.ipAddress")
    @Mapping(target = "filialName", source = "filial.shortName")
    @Mapping(target = "filialId", source = "filial.id")
    @Mapping(target = "costsGroupName", source = "costsGroup.costsGroupName")
    @Mapping(target = "costsGroupId", source = "costsGroup.id")
    @Mapping(target = "cardNumber", source = "card.cardNumber")
    @Mapping(target = "cardId", source = "card.id")
    @Mapping(target = "apnName", source = "card.apnName")
    CardEmissionDTO toCardEmissionDTO(CardEmission cardEmission);

    List<CardEmissionDTO> toCardEmissionDTO(List<CardEmission> cardEmissions);
}
