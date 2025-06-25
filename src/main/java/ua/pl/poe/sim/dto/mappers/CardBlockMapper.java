package ua.pl.poe.sim.dto.mappers;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ua.pl.poe.sim.dto.CardBlockDTO;
import ua.pl.poe.sim.entity.CardBlock;
import ua.pl.poe.sim.service.CardService;

@Mapper(componentModel = "spring")
public abstract class CardBlockMapper {
    @Mapping(target = "cardId", source = "card.id")
    public abstract CardBlockDTO toCardBlockDTO(CardBlock cardBlock);

    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    public abstract CardBlock toCardBlock(@MappingTarget CardBlock cardBlock, CardBlockDTO cardBlockDTO, CardService cardService);

    @AfterMapping
    protected void addCardInfo(@MappingTarget CardBlock cardBlock, CardBlockDTO cardBlockDTO, CardService cardService) {
        cardBlock.setCard(cardService.fetchCardById(cardBlockDTO.getCardId()));
    }

}
