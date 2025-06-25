package ua.pl.poe.sim.dto.mappers;

import org.mapstruct.Mapper;
import ua.pl.poe.sim.dto.OperatorDTO;
import ua.pl.poe.sim.entity.dictionary.Operator;

@Mapper(componentModel = "spring")
public interface OperatorMapper {
    OperatorDTO operatorToOperatorDTO(Operator operator);

    Operator operatorDTOToOperator(OperatorDTO operatorDTO);
}
