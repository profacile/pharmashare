package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.rest.dto.request.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {
    @Test void patchVideAutoriseMaisChampBlancRefuse() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertTrue(validator.validate(new ModificationPharmacieRequest(null, null)).isEmpty());
            assertFalse(validator.validate(new ModificationPharmacieRequest(" ", null)).isEmpty());
            assertFalse(validator.validate(new ModificationPharmacieRequest(null, "a".repeat(256))).isEmpty());
        }
    }

    @Test void habilitationAbsenteEstDistincteDeFalse() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertFalse(validator.validate(new ModificationHabilitationRequest(null)).isEmpty());
            assertTrue(validator.validate(new ModificationHabilitationRequest(false)).isEmpty());
        }
    }
}
