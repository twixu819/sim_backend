package ua.pl.poe.sim.dto.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.pl.poe.sim.dto.TariffDTO;
import ua.pl.poe.sim.entity.Tariff;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TariffMapper {
    @Mapping(source = "operator.id", target = "operatorId")
    @Mapping(source = "operator.operatorName", target = "operatorName")
    TariffDTO tariffToTariffDTO(Tariff tariff);

    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(source = "operatorId", target = "operator.id")
    @Mapping(source = "operatorName", target = "operator.operatorName")
    Tariff tariffDTOToTariff(TariffDTO tariffDTO);

    List<TariffDTO> tariffsToTariffDTOs(List<Tariff> tariffs);
}
