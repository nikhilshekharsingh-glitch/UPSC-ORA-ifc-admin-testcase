package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;

import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails.EligibilityDetails;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;



@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionEligitibilityGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyEligibility", description = "Latency of UpdateVacancyEligibility GraphQL endpoint")
    @Mutation("updateVacancyEligibility")
    @Description("Update vacancy eligibility")
    public Vacancy updateVacancyEligibility(
            @Name("vacancyEligibility") VacancySectionInput newVacancyEligibility) {
        GraphQLLogHelper.logRequest("updateVacancyEligibility", newVacancyEligibility);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyEligibility.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update", newVacancyEligibility.getVacancyId());
            throw new AppException(
                    "Vacany with VacancyId " + newVacancyEligibility.getVacancyId() + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyEligibility.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyEligibility.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getEligibility() == null) {
            EligibilityDetails tmpEligibilityDetails = new EligibilityDetails();
            formData.setEligibility(tmpEligibilityDetails);
        }

        EligibilityDetails eligibilityDetails = formData.getEligibility();

        eligibilityDetails.setCategory(newVacancyEligibility.getFormData().getEligibility().getCategory());
        eligibilityDetails.setGender(newVacancyEligibility.getFormData().getEligibility().getGender());
        eligibilityDetails.setPwbd(newVacancyEligibility.getFormData().getEligibility().getPwbd());
        eligibilityDetails.setLanguage(newVacancyEligibility.getFormData().getEligibility().getLanguage());
        eligibilityDetails.setStateSpecific(newVacancyEligibility.getFormData().getEligibility().isStateSpecific());
        eligibilityDetails.setState(newVacancyEligibility.getFormData().getEligibility().getState());
        eligibilityDetails.setAlcApplicable(newVacancyEligibility.getFormData().getEligibility().isAlcApplicable());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyEligibility", response);
        return response;
    }

}
