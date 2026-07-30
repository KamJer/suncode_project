package pl.kamjer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.kamjer.entity.TabelaTestowa;

public interface TabelaTestowaRepository extends JpaRepository<TabelaTestowa, Long> {
}
