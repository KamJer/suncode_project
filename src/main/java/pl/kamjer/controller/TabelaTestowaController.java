package pl.kamjer.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pl.kamjer.entity.TabelaTestowa;
import pl.kamjer.service.TabelaTestowaService;
import pl.kamjer.validation.ValidColumn;

import java.util.List;

@RestController
@RequestMapping("/api/data")
@CrossOrigin(origins = "http://localhost:5173")
@Validated
public class TabelaTestowaController {

    private final TabelaTestowaService service;

    public TabelaTestowaController(TabelaTestowaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<TabelaTestowa>> getData(
            @RequestParam @Valid @ValidColumn String column,
            @RequestParam String mode) {

        List<TabelaTestowa> result;
        switch (mode) {
            case "duplicates" -> result = service.findDuplicates(column);
            case "unique" -> result = service.findUnique(column);
            default -> throw new IllegalArgumentException("Mode must be 'duplicates' or 'unique'");
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/columns")
    public ResponseEntity<List<String>> getColumns() {
        return ResponseEntity.ok(service.getAvailableColumns());
    }
}
