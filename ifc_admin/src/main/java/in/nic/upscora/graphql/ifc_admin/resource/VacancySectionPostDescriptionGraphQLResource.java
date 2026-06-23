package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;

import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;

import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.postdescription.PostDescription;

import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionPostDescriptionGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyPostDescription", description = "Latency of updateVacancyPostDescription GraphQL endpoint")
    @Mutation("updateVacancyPostDescription")
    @Description("Update vacancy post description")
    public Vacancy updateVacancyPostDescription(
            @Name("vacancyPostDescription") VacancySectionInput newVacancyPostDescription) {
        GraphQLLogHelper.logRequest("updateVacancyPostDescription", newVacancyPostDescription);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyPostDescription.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update",
                    newVacancyPostDescription.getVacancyId());
            throw new AppException("Vacany with VacancyId " + newVacancyPostDescription.getVacancyId()
                    + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyPostDescription.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyPostDescription.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getPostDescription() == null) {
            PostDescription tmpPostDescription = new PostDescription();
            formData.setPostDescription(tmpPostDescription);
        }

        PostDescription postDescription = formData.getPostDescription();

        postDescription.setEnabled(newVacancyPostDescription.getFormData().getPostDescription().isEnabled());
        postDescription.setSelected(newVacancyPostDescription.getFormData().getPostDescription().getSelected());
        postDescription.setDetails(newVacancyPostDescription.getFormData().getPostDescription().getDetails());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyPostDescription", response);
        return response;
    }

}
