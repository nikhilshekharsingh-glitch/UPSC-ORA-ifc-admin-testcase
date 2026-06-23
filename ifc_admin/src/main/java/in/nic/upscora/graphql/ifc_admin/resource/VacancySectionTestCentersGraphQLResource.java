package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;

import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;

import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.testcenterdetails.TestCenterDetails;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionTestCentersGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyTestCenters", description = "Latency of updateVacancyTestCenters GraphQL endpoint")
    @Mutation("updateVacancyTestCenters")
    @Description("Update vacancy test centers")
    public Vacancy updateVacancyTestCenters(
            @Name("vacancyTestCenters") VacancySectionInput newVacancyTestCenters) {
        GraphQLLogHelper.logRequest("updateVacancyTestCenters", newVacancyTestCenters);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyTestCenters.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update", newVacancyTestCenters.getVacancyId());
            throw new AppException(
                    "Vacany with VacancyId " + newVacancyTestCenters.getVacancyId() + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyTestCenters.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyTestCenters.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getTestCenters() == null) {
            TestCenterDetails tmpTestCenterDetails = new TestCenterDetails();
            formData.setTestCenters(tmpTestCenterDetails);
        }

        TestCenterDetails testCenterDetails = formData.getTestCenters();

        testCenterDetails.setEnabled(newVacancyTestCenters.getFormData().getTestCenters().isEnabled());
        testCenterDetails.setAllowPreference(newVacancyTestCenters.getFormData().getTestCenters().isAllowPreference());
        testCenterDetails.setMaxPreferences(newVacancyTestCenters.getFormData().getTestCenters().getMaxPreferences());
        testCenterDetails.setCenters(newVacancyTestCenters.getFormData().getTestCenters().getCenters());
        testCenterDetails.setRemarks(newVacancyTestCenters.getFormData().getTestCenters().getRemarks());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyTestCenters", response);
        return response;
    }

}
