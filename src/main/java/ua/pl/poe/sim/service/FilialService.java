package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.dictionary.Filial;
import ua.pl.poe.sim.repository.FilialRepository;

import java.util.List;
import java.util.Optional;

@Service
public class FilialService {

    private final FilialRepository filialRepository;

    public FilialService(FilialRepository filialRepository) {
        this.filialRepository = filialRepository;
    }

    public List<Filial> fetchAllFilials() {
        return filialRepository.findAll();
    }

    public Optional<Filial> fetchFilialById(Integer id) {
        return filialRepository.findById(id);
    }

}
