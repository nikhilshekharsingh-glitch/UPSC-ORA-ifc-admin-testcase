package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.applicationfees.ApplicationFees;

import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionApplicationFeeGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyApplicationFee", description = "Latency of UpdateVacancyApplicationFee GraphQL endpoint")
    @Mutation("updateVacancyApplicationFee")
    @Description("Update vacancy application fees")
    public Vacancy updateVacancyApplicationFee(
            @Name("vacancyApplicationFee") VacancySectionInput newVacancyApplicationFee) {
        GraphQLLogHelper.logRequest("updateVacancyApplicationFee", newVacancyApplicationFee);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyApplicationFee.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update",
                    newVacancyApplicationFee.getVacancyId());
            throw new AppException("Vacany with VacancyId " + newVacancyApplicationFee.getVacancyId()
                    + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyApplicationFee.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyApplicationFee.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getApplicationFee() == null) {
            ApplicationFees tmpApplicationFees = new ApplicationFees();
            formData.setApplicationFee(tmpApplicationFees);
        }

        ApplicationFees applicationFees = formData.getApplicationFee();

        applicationFees.setEnabled(newVacancyApplicationFee.getFormData().getApplicationFee().isEnabled());
        applicationFees.setType(newVacancyApplicationFee.getFormData().getApplicationFee().getType());
        applicationFees.setCategoryGenderWise(
                newVacancyApplicationFee.getFormData().getApplicationFee().getCategoryGenderWise());
        applicationFees.setRemarks(newVacancyApplicationFee.getFormData().getApplicationFee().getRemarks());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyApplicationFee", response);
        return response;
    }

}
