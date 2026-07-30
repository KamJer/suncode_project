package pl.kamjer.service;

import org.springframework.stereotype.Service;
import pl.kamjer.entity.TabelaTestowa;
import pl.kamjer.repository.TabelaTestowaRepository;

import java.util.List;

@Service
public class TabelaTestowaService {

    private final TabelaTestowaRepository repository;

    public TabelaTestowaService(TabelaTestowaRepository repository) {
        this.repository = repository;
    }

    public List<TabelaTestowa> findDuplicates(String column) {
        return repository.findAllByColumnDuplicates(column);
    }

    public List<TabelaTestowa> findUnique(String column) {
        return repository.findAllByColumnUnique(column);
    }

    public List<String> getAvailableColumns() {
        return List.of("kolumna1", "kolumna2", "kolumna3", "kolumna4");
    }
}
