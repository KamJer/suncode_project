package pl.kamjer.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.Metamodel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.kamjer.entity.TabelaTestowa;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TabelaTestowaServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Metamodel metamodel;

    @Mock
    private EntityType<TabelaTestowa> entityType;

    @InjectMocks
    private TabelaTestowaService service;

    @BeforeEach
    void setUp() {
        var idAttr = mock(Attribute.class);
        when(idAttr.getName()).thenReturn("id");

        var col1Attr = mock(Attribute.class);
        when(col1Attr.getName()).thenReturn("kolumna1");

        var col2Attr = mock(Attribute.class);
        when(col2Attr.getName()).thenReturn("kolumna2");

        var col3Attr = mock(Attribute.class);
        when(col3Attr.getName()).thenReturn("kolumna3");

        var col4Attr = mock(Attribute.class);
        when(col4Attr.getName()).thenReturn("kolumna4");

        when(entityManager.getMetamodel()).thenReturn(metamodel);
        when(metamodel.entity(TabelaTestowa.class)).thenReturn(entityType);

        Set rawAttrs = Set.of(idAttr, col1Attr, col2Attr, col3Attr, col4Attr);
        doReturn(rawAttrs).when(entityType).getAttributes();

        service.initColumns();
    }

    @Test
    void shouldReturnAvailableColumnsWithoutId() {
        List<String> columns = service.getAvailableColumns();

        assertThat(columns).containsExactlyInAnyOrder("kolumna1", "kolumna2", "kolumna3", "kolumna4");
        assertThat(columns).doesNotContain("id");
        assertThat(columns).hasSize(4);
    }

    @Test
    void shouldThrowForInvalidColumn() {
        assertThatThrownBy(() -> service.findDuplicates("nieistniejaca"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Nieprawidłowa nazwa kolumny");
    }

    @Test
    void shouldThrowForEmptyColumn() {
        assertThatThrownBy(() -> service.findUnique(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Nieprawidłowa nazwa kolumny");
    }

    @Test
    void shouldThrowForNullColumn() {
        assertThatThrownBy(() -> service.findDuplicates(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Nieprawidłowa nazwa kolumny");
    }

    @Test
    void shouldFindDuplicates() {
        Query query = mock(Query.class);
        TabelaTestowa row1 = new TabelaTestowa();
        row1.setId(1L);
        row1.setKolumna1("dup");
        TabelaTestowa row2 = new TabelaTestowa();
        row2.setId(2L);
        row2.setKolumna1("dup");

        when(entityManager.createNativeQuery(contains("COUNT(*) > 1"), eq(TabelaTestowa.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(row1, row2));

        List<TabelaTestowa> result = service.findDuplicates("kolumna1");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getKolumna1()).isEqualTo("dup");
        verify(entityManager).createNativeQuery(argThat(sql -> sql.contains("COUNT(*) > 1")), eq(TabelaTestowa.class));
    }

    @Test
    void shouldFindUnique() {
        Query query = mock(Query.class);
        TabelaTestowa row = new TabelaTestowa();
        row.setId(1L);
        row.setKolumna1("unique");

        when(entityManager.createNativeQuery(contains("COUNT(*) = 1"), eq(TabelaTestowa.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(row));

        List<TabelaTestowa> result = service.findUnique("kolumna1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getKolumna1()).isEqualTo("unique");
        verify(entityManager).createNativeQuery(argThat(sql -> sql.contains("COUNT(*) = 1")), eq(TabelaTestowa.class));
    }

    @Test
    void shouldBuildCorrectDuplicateSql() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(TabelaTestowa.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        service.findDuplicates("kolumna2");

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(sqlCaptor.capture(), eq(TabelaTestowa.class));

        String sql = sqlCaptor.getValue();
        assertThat(sql).contains("kolumna2");
        assertThat(sql).contains("COUNT(*) > 1");
        assertThat(sql).contains("tabela_testowa");
    }

    @Test
    void shouldBuildCorrectUniqueSql() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(TabelaTestowa.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        service.findUnique("kolumna3");

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(sqlCaptor.capture(), eq(TabelaTestowa.class));

        String sql = sqlCaptor.getValue();
        assertThat(sql).contains("kolumna3");
        assertThat(sql).contains("COUNT(*) = 1");
        assertThat(sql).contains("tabela_testowa");
    }

    @Test
    void shouldWorkWithBigIntColumn() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(TabelaTestowa.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        service.findDuplicates("kolumna4");

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(sqlCaptor.capture(), eq(TabelaTestowa.class));
        assertThat(sqlCaptor.getValue()).contains("kolumna4");
    }

    @Test
    void shouldReturnEmptyListWhenNoDuplicates() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(TabelaTestowa.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        List<TabelaTestowa> result = service.findDuplicates("kolumna2");

        assertThat(result).isEmpty();
    }
}
