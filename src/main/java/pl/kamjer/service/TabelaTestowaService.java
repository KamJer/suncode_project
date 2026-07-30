package pl.kamjer.service;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.metamodel.Attribute;
import org.springframework.stereotype.Service;
import pl.kamjer.entity.TabelaTestowa;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TabelaTestowaService {

    private Set<String> possibleColumns;

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    void initColumns() {
        possibleColumns = entityManager.getMetamodel()
                .entity(TabelaTestowa.class)
                .getAttributes()
                .stream()
                .map(Attribute::getName)
                .filter(name -> !name.equals("id"))
                .collect(Collectors.toUnmodifiableSet());
    }

    public List<TabelaTestowa> findDuplicates(String column) {
        validateColumn(column);
        String sql = "SELECT * FROM tabela_testowa WHERE " + column + " IN (" +
                "SELECT " + column + " FROM tabela_testowa GROUP BY " + column +
                " HAVING COUNT(*) > 1)";
        return entityManager.createNativeQuery(sql, TabelaTestowa.class)
                .getResultList();
    }

    public List<TabelaTestowa> findUnique(String column) {
        validateColumn(column);
        String sql = "SELECT * FROM tabela_testowa WHERE " + column + " IN (" +
                "SELECT " + column + " FROM tabela_testowa GROUP BY " + column +
                " HAVING COUNT(*) = 1)";
        return entityManager.createNativeQuery(sql, TabelaTestowa.class)
                .getResultList();
    }

    public List<String> getAvailableColumns() {
        return List.copyOf(possibleColumns);
    }

    private void validateColumn(String column) {
        if (column == null || !possibleColumns.contains(column)) {
            throw new IllegalArgumentException("Nieprawidłowa nazwa kolumny: " + column +
                    ". Dozwolone: " + possibleColumns);
        }
    }
}
