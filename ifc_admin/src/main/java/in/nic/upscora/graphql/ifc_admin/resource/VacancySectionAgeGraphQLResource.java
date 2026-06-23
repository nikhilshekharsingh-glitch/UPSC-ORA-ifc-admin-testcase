package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails.AgeDetails;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionAgeGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyAgeRequirements", description = "Latency of UpdateVacancyAgeRequirements GraphQL endpoint")
    @Mutation("updateVacancyAgeRequirements")
    @Description("Update vacancy age requirements")
    public Vacancy updateVacancyAgeRequirements(
            @Name("vacancyAgeRequirements") VacancySectionInput newVacancyAgeRequirements) {
        GraphQLLogHelper.logRequest("updateVacancyAgeRequirements", newVacancyAgeRequirements);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyAgeRequirements.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update",
                    newVacancyAgeRequirements.getVacancyId());
            throw new AppException("Vacany with VacancyId " + newVacancyAgeRequirements.getVacancyId()
                    + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyAgeRequirements.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyAgeRequirements.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getAge() == null) {
            AgeDetails tmpAgeDetails = new AgeDetails();
            formData.setAge(tmpAgeDetails);
        }

        AgeDetails ageDetails = formData.getAge();

        ageDetails.setCategoryWise(newVacancyAgeRequirements.getFormData().getAge().getCategoryWise());
        ageDetails.setCombinationRules(newVacancyAgeRequirements.getFormData().getAge().getCombinationRules());
        ageDetails.setEnabled(newVacancyAgeRequirements.getFormData().getAge().isEnabled());
        ageDetails.setMaxAge(newVacancyAgeRequirements.getFormData().getAge().getMaxAge());
        ageDetails.setMinAge(newVacancyAgeRequirements.getFormData().getAge().getMinAge());
        ageDetails.setRelaxations(newVacancyAgeRequirements.getFormData().getAge().getRelaxations());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyAgeRequirements", response);
        return response;
    }

}
