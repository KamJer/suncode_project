package pl.kamjer.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import pl.kamjer.entity.TabelaTestowa;

import java.util.List;
import java.util.Set;

@Repository
public class TabelaTestowaRepositoryImpl implements TabelaTestowaRepositoryCustom {

    private static final Set<String> DOZWOLONE_KOLUMNY = Set.of(
            "kolumna1", "kolumna2", "kolumna3", "kolumna4"
    );

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<TabelaTestowa> findAllByColumnDuplicates(String column) {
        validateColumn(column);
        String sql = "SELECT * FROM tabela_testowa WHERE " + column + " IN (" +
                     "SELECT " + column + " FROM tabela_testowa GROUP BY " + column +
                     " HAVING COUNT(*) > 1)";
        return entityManager.createNativeQuery(sql, TabelaTestowa.class)
                .getResultList();
    }

    @Override
    public List<TabelaTestowa> findAllByColumnUnique(String column) {
        validateColumn(column);
        String sql = "SELECT * FROM tabela_testowa WHERE " + column + " IN (" +
                     "SELECT " + column + " FROM tabela_testowa GROUP BY " + column +
                     " HAVING COUNT(*) = 1)";
        return entityManager.createNativeQuery(sql, TabelaTestowa.class)
                .getResultList();
    }

    private void validateColumn(String column) {
        if (!DOZWOLONE_KOLUMNY.contains(column)) {
            throw new IllegalArgumentException("Nieprawidłowa nazwa kolumny: " + column +
                    ". Dozwolone: " + DOZWOLONE_KOLUMNY);
        }
    }
}
