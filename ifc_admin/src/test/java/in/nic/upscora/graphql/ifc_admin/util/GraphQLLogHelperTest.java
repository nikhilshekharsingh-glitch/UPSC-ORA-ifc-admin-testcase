package in.nic.upscora.graphql.ifc_admin.util;

import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancyInput;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class GraphQLLogHelperTest {

    @Test
    void logRequest_withNull_doesNotThrow() {
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", null));
    }

    @Test
    void logRequest_withVacancyInput_doesNotThrow() {
        VacancyInput input = new VacancyInput();
        input.setId("V-1");
        input.setVacancyNumber("VN-1");
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("createVacancy", input));
    }

    @Test
    void logRequest_withVacancySectionInput_doesNotThrow() {
        VacancySectionInput input = new VacancySectionInput();
        input.setVacancyId("V-1");
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("updateSection", input));
    }

    @Test
    void logRequest_withVacancy_doesNotThrow() {
        Vacancy v = new Vacancy();
        v.setVacancyId("V-1");
        v.setVacancyNumber("VN-1");
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", v));
    }

    @Test
    void logResponse_withVacancy_doesNotThrow() {
        Vacancy v = new Vacancy();
        v.setVacancyId("V-1");
        assertDoesNotThrow(() -> GraphQLLogHelper.logResponse("op", v));
    }

    @Test
    void logResponse_withNull_doesNotThrow() {
        assertDoesNotThrow(() -> GraphQLLogHelper.logResponse("op", null));
    }

    @Test
    void fields_nullInput_returnsEmptyMap() {
        Map<String, Object> result = GraphQLLogHelper.fields((Object[]) null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void fields_evenPairs_returnsCorrectMap() {
        Map<String, Object> result = GraphQLLogHelper.fields("key1", "val1", "key2", 42);
        assertEquals(2, result.size());
        assertEquals("val1", result.get("key1"));
        assertEquals(42, result.get("key2"));
    }

    @Test
    void fields_oddPairs_ignoresLastKey() {
        Map<String, Object> result = GraphQLLogHelper.fields("key1", "val1", "key2");
        assertEquals(1, result.size());
    }

    @Test
    void fields_emptyArgs_returnsEmptyMap() {
        assertTrue(GraphQLLogHelper.fields().isEmpty());
    }

    @Test
    void logRequest_withCollection_doesNotThrow() {
        Vacancy v = new Vacancy();
        v.setVacancyId("V-1");
        v.setVacancyNumber("VN-1");
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", List.of(v)));
    }

    @Test
    void logRequest_withEmptyCollection_doesNotThrow() {
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", List.of()));
    }

    @Test
    void logRequest_withMap_containingVacancyId_doesNotThrow() {
        Map<String, Object> map = Map.of("vacancyId", "V-1", "vacancyNumber", "VN-1");
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", map));
    }

    @Test
    void logRequest_withMap_containingIdKey_doesNotThrow() {
        Map<String, Object> map = Map.of("id", "V-2");
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", map));
    }

    @Test
    void logRequest_withUnknownObject_doesNotThrow() {
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", new Object()));
    }

    @Test
    void logRequest_vacancyInput_noIds_doesNotThrow() {
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", new VacancyInput()));
    }

    @Test
    void logRequest_vacancySectionInput_noId_doesNotThrow() {
        assertDoesNotThrow(() -> GraphQLLogHelper.logRequest("op", new VacancySectionInput()));
    }
}
