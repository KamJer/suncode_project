package pl.kamjer.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tabela_testowa")
public class TabelaTestowa {

    @Id
    private Long id;

    private String kolumna1;

    private String kolumna2;

    private String kolumna3;

    private Long kolumna4;
}
