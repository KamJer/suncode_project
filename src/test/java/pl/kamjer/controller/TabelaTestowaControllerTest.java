package pl.kamjer.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TabelaTestowaControllerTest {

    @LocalServerPort
    private int port;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void shouldReturnColumns() {
        ResponseEntity<List<String>> response = restWithExceptions().exchange(
                url("/api/data/columns"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactlyInAnyOrder("kolumna1", "kolumna2", "kolumna3", "kolumna4");
    }

    @Test
    void shouldReturnDuplicateRows() {
        var response = restWithExceptions().exchange(
                url("/api/data?column=kolumna1&mode=duplicates"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(5);
        assertThat(response.getBody()).extracting(r -> ((Number) r.get("id")).longValue())
                .containsExactlyInAnyOrder(4L, 5L, 6L, 7L, 9L);
    }

    @Test
    void shouldReturnUniqueRows() {
        var response = restWithExceptions().exchange(
                url("/api/data?column=kolumna1&mode=unique"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(5);
        assertThat(response.getBody()).extracting(r -> ((Number) r.get("id")).longValue())
                .containsExactlyInAnyOrder(1L, 2L, 3L, 8L, 10L);
    }

    @Test
    void shouldReturnAllColumnsInResponse() {
        var response = restWithExceptions().exchange(
                url("/api/data?column=kolumna1&mode=duplicates"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        assertThat(response.getBody()).isNotEmpty();
        assertThat(response.getBody().get(0)).containsKeys("id", "kolumna1", "kolumna2", "kolumna3", "kolumna4");
    }

    @Test
    void shouldReturnEachRowOnlyOnce() {
        var response = restWithExceptions().exchange(
                url("/api/data?column=kolumna1&mode=duplicates"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        assertThat(response.getBody()).hasSize(5);
        List<Long> ids = response.getBody().stream()
                .map(r -> ((Number) r.get("id")).longValue()).toList();
        assertThat(ids).doesNotHaveDuplicates();
    }

    @Test
    void shouldHandleInvalidColumn() {
        var response = restWithoutExceptions().exchange(
                url("/api/data?column=nieistniejaca&mode=duplicates"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, Object>>() {});
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    @Test
    void shouldHandleInvalidMode() {
        var response = restWithoutExceptions().exchange(
                url("/api/data?column=kolumna1&mode=invalid"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, Object>>() {});
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    @Test
    void shouldHandleMissingColumn() {
        var response = restWithoutExceptions().exchange(
                url("/api/data?mode=duplicates"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, Object>>() {});
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    @Test
    void shouldFindDuplicatesInAllColumns() {
        for (String col : List.of("kolumna1", "kolumna2", "kolumna3", "kolumna4")) {
            var response = restWithExceptions().exchange(
                    url("/api/data?column=" + col + "&mode=duplicates"),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {});
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotEmpty();
        }
    }

    @Test
    void shouldFindUniqueInAllColumns() {
        for (String col : List.of("kolumna1", "kolumna2", "kolumna3", "kolumna4")) {
            var response = restWithExceptions().exchange(
                    url("/api/data?column=" + col + "&mode=unique"),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {});
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotEmpty();
        }
    }

    @Test
    void duplicatesAndUniqueShouldNotOverlap() {
        var dupResponse = restWithExceptions().exchange(
                url("/api/data?column=kolumna1&mode=duplicates"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        var uniqResponse = restWithExceptions().exchange(
                url("/api/data?column=kolumna1&mode=unique"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        List<Long> dupIds = dupResponse.getBody().stream()
                .map(r -> ((Number) r.get("id")).longValue()).toList();
        List<Long> uniqIds = uniqResponse.getBody().stream()
                .map(r -> ((Number) r.get("id")).longValue()).toList();
        assertThat(dupIds).doesNotContainAnyElementsOf(uniqIds);
    }

    @Test
    void shouldReturn200ForValidRequest() {
        var response = restWithExceptions().exchange(
                url("/api/data?column=kolumna1&mode=duplicates"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<String>() {});
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // Default RestTemplate: throws on 4xx/5xx.
    // Used for happy-path tests where any server error should immediately
    // fail the test as an exception rather than passing silently.
    private RestTemplate restWithExceptions() {
        return new RestTemplate();
    }

    // RestTemplate with error handling disabled.
    // Used for tests that intentionally trigger 4xx/5xx responses so they
    // can inspect and assert the actual status code via ResponseEntity
    // instead of catching Http(Client|Server)ErrorException.
    private RestTemplate restWithoutExceptions() {
        RestTemplate rt = new RestTemplate();
        rt.setErrorHandler(response -> false);
        return rt;
    }
}
