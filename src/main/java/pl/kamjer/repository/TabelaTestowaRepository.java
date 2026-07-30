package pl.kamjer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kamjer.entity.TabelaTestowa;

@Repository
public interface TabelaTestowaRepository extends JpaRepository<TabelaTestowa, Long>, TabelaTestowaRepositoryCustom {
}
