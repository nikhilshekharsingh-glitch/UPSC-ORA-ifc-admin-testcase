package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;

import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;

import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.miscellaneousdetails.MiscellaneousDetails;

import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;



@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionMiscelleaneousGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyMiscDetails", description = "Latency of UpdateVacancyMiscDetails GraphQL endpoint")
    @Mutation("updateVacancyMiscDetails")
    @Description("Update vacancy miscellaneous details")
    public Vacancy updateVacancyMiscDetails(
            @Name("vacancyMiscellaneous") VacancySectionInput newVacancyMiscellaneous) {
        GraphQLLogHelper.logRequest("updateVacancyMiscDetails", newVacancyMiscellaneous);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyMiscellaneous.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update", newVacancyMiscellaneous.getVacancyId());
            throw new AppException("Vacany with VacancyId " + newVacancyMiscellaneous.getVacancyId()
                    + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyMiscellaneous.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyMiscellaneous.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getMiscellaneous() == null) {
            MiscellaneousDetails tmpMiscDetails = new MiscellaneousDetails();
            formData.setMiscellaneous(tmpMiscDetails);
        }

        MiscellaneousDetails miscDetails = formData.getMiscellaneous();

        miscDetails.setCustomTitle(newVacancyMiscellaneous.getFormData().getMiscellaneous().getCustomTitle());
        miscDetails.setQuestionsEnabled(newVacancyMiscellaneous.getFormData().getMiscellaneous().isQuestionsEnabled());
        miscDetails.setQuestions(newVacancyMiscellaneous.getFormData().getMiscellaneous().getQuestions());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyMiscDetails", response);
        return response;
    }

}
