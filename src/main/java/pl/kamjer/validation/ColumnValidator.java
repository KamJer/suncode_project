package pl.kamjer.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import pl.kamjer.service.TabelaTestowaService;

public class ColumnValidator implements ConstraintValidator<ValidColumn, String> {

    private final TabelaTestowaService service;

    public ColumnValidator(TabelaTestowaService service) {
        this.service = service;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return service.getAvailableColumns().contains(value);
    }
}
