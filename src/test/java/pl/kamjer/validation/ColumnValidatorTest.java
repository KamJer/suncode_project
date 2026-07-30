package pl.kamjer.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.kamjer.service.TabelaTestowaService;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ColumnValidatorTest {

    @Mock
    private TabelaTestowaService service;

    private ColumnValidator validator;

    @BeforeEach
    void setUp() {
        lenient().when(service.getAvailableColumns()).thenReturn(List.of("kolumna1", "kolumna2", "kolumna3", "kolumna4"));
        validator = new ColumnValidator(service);
    }

    @Test
    void shouldReturnTrueForValidColumn() {
        assertThat(validator.isValid("kolumna1", null)).isTrue();
    }

    @Test
    void shouldReturnFalseForInvalidColumn() {
        assertThat(validator.isValid("nieistniejaca", null)).isFalse();
    }

    @Test
    void shouldReturnFalseForNullColumn() {
        assertThat(validator.isValid(null, null)).isFalse();
    }

    @Test
    void shouldReturnFalseForEmptyColumn() {
        assertThat(validator.isValid("", null)).isFalse();
    }
}
