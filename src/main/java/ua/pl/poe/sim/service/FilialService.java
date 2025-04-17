package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.dictionary.Filial;
import ua.pl.poe.sim.repository.FilialRepository;

import java.util.List;

@Service
public class FilialService {

    private final FilialRepository filialRepository;

    public FilialService(FilialRepository filialRepository) {
        this.filialRepository = filialRepository;
    }

    public List<Filial> fetchAllFilials() {
        return filialRepository.findAll();
    }

}
