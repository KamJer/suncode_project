package pl.kamjer.repository;

import pl.kamjer.entity.TabelaTestowa;
import java.util.List;

public interface TabelaTestowaRepositoryCustom {
    List<TabelaTestowa> findAllByColumnDuplicates(String column);
    List<TabelaTestowa> findAllByColumnUnique(String column);
}
