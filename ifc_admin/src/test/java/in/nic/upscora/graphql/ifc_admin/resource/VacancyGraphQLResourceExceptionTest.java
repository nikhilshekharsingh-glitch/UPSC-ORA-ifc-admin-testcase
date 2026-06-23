package in.nic.upscora.graphql.ifc_admin.resource;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import in.nic.upscora.graphql.ifc_admin.exception.AppException;

@QuarkusTest
class VacancyGraphQLResourceExceptionTest {

    @Inject
    VacancyGraphQLResource resource;

    @Test
    void testCreateVacancy_ThrowsExceptionOnNull() {
        assertThrows(AppException.class, () -> {
            resource.createVacancyFull(null);
        });
    }

    @Test
    void testUpdateVacancy_ThrowsExceptionOnNullInput() {
        // Code direct validation ke bina getVacancyNumber() call kar rha hai, isiliye NPE catch hoga
        assertThrows(NullPointerException.class, () -> {
            resource.updateVacancyByVacancyNumber(null);
        });
    }
}
