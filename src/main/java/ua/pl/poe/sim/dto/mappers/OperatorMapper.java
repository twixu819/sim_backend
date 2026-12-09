package ua.pl.poe.sim.dto.mappers;

import org.mapstruct.Mapper;
import ua.pl.poe.sim.dto.OperatorDTO;
import ua.pl.poe.sim.entity.dictionary.Operator;

@Mapper(componentModel = "spring")
public interface OperatorMapper {
    OperatorDTO toOperatorDTO(Operator operator);

    Operator toOperator(OperatorDTO operatorDTO);
}
