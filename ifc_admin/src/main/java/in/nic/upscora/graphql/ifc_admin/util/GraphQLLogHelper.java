package in.nic.upscora.graphql.ifc_admin.util;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancyInput;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import io.quarkus.logging.Log;

public final class GraphQLLogHelper {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    private GraphQLLogHelper() {
    }

    public static void logRequest(String operation, Object request) {
        Log.infof("%s %s request: %s", buildCorrelation(request), operation, toJson(request));
    }

    public static void logResponse(String operation, Object response) {
        Log.infof("%s %s response: %s", buildCorrelation(response), operation, toJson(response));
    }

    public static Map<String, Object> fields(Object... keyValues) {
        LinkedHashMap<String, Object> fields = new LinkedHashMap<>();

        if (keyValues == null) {
            return fields;
        }

        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            fields.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }

        return fields;
    }

    private static String buildCorrelation(Object value) {
        if (value instanceof Collection<?> collection && !collection.isEmpty()) {
            return buildCorrelation(collection.iterator().next());
        }

        if (value instanceof Map<?, ?> map) {
            return buildCorrelationFromMap(map);
        }

        if (value instanceof VacancyInput vacancyInput) {
            return buildCorrelationFromValues(vacancyInput.getId(), vacancyInput.getVacancyNumber());
        }

        if (value instanceof VacancySectionInput vacancySectionInput) {
            return buildCorrelationFromValues(vacancySectionInput.getVacancyId(), null);
        }

        if (value instanceof Vacancy vacancy) {
            return buildCorrelationFromValues(vacancy.getVacancyId(), vacancy.getVacancyNumber());
        }

        return "correlation|unknown";
    }

    private static String buildCorrelationFromMap(Map<?, ?> map) {
        Object vacancyId = map.containsKey("vacancyId") ? map.get("vacancyId") : map.get("id");
        Object vacancyNumber = map.containsKey("vacancyNumber") ? map.get("vacancyNumber") : map.get("vacancyNum");

        return buildCorrelationFromValues(vacancyId, vacancyNumber);
    }

    private static String buildCorrelationFromValues(Object vacancyIdValue, Object vacancyNumberValue) {
        String vacancyId = vacancyIdValue == null ? null : String.valueOf(vacancyIdValue);
        String vacancyNumber = vacancyNumberValue == null ? null : String.valueOf(vacancyNumberValue);

        StringBuilder correlation = new StringBuilder("correlation");

        if (hasText(vacancyId)) {
            correlation.append("|vacancyId=").append(vacancyId);
        }

        if (hasText(vacancyNumber)) {
            correlation.append("|vacancyNumber=").append(vacancyNumber);
        }

        if (!hasText(vacancyId) && !hasText(vacancyNumber)) {
            correlation.append("|unknown");
        }

        return correlation.toString();
    }

    private static String toJson(Object value) {
        if (value == null) {
            return "null";
        }

        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            Log.warnf(e, "Failed to serialize %s to JSON for logging", value.getClass().getSimpleName());
            return String.valueOf(value);
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
