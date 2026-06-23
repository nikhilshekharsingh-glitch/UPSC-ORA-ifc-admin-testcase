package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;

import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.educationdetails.EducationDetails;

import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;



@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionEducationGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyEducation", description = "Latency of UpdateVacancyEducation GraphQL endpoint")
    @Mutation("updateVacancyEducation")
    @Description("Update vacancy education details")
    public Vacancy updateVacancyEducation(
            @Name("vacancyEducationDetails") VacancySectionInput newVacancyEducationDetails) {
        GraphQLLogHelper.logRequest("updateVacancyEducation", newVacancyEducationDetails);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyEducationDetails.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update",
                    newVacancyEducationDetails.getVacancyId());
            throw new AppException("Vacany with VacancyId " + newVacancyEducationDetails.getVacancyId()
                    + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyEducationDetails.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyEducationDetails.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getEducation() == null) {
            EducationDetails tmpEducationDetails = new EducationDetails();
            formData.setEducation(tmpEducationDetails);
        }

        EducationDetails educationDetails = formData.getEducation();

        educationDetails.setEssential(newVacancyEducationDetails.getFormData().getEducation().getEssential());
        educationDetails.setDesirable(newVacancyEducationDetails.getFormData().getEducation().getDesirable());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyEducation", response);
        return response;
    }

}
