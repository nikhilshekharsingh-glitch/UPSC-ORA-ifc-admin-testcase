package in.nic.upscora.graphql.ifc_admin.resource;

import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;

import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;

import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.reservationdetails.ReservationDetails;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;



@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancySectionReservationGraphQLResource {

    private final VacancyService vacancyService;

    @Timed(value = "timerUpdateVacancyReservation", description = "Latency of updateVacancyReservation GraphQL endpoint")
    @Mutation("updateVacancyReservation")
    @Description("Update vacancy reservation")
    public Vacancy updateVacancyReservation(
            @Name("vacancyReservation") VacancySectionInput newVacancyReservation) {
        GraphQLLogHelper.logRequest("updateVacancyReservation", newVacancyReservation);

        // Vacancy Should exist
        if (!vacancyService.vacancyIdExists(newVacancyReservation.getVacancyId())) {
            Log.infof("Vacany with VacancyId %s does not exist. Cannot update", newVacancyReservation.getVacancyId());
            throw new AppException(
                    "Vacany with VacancyId " + newVacancyReservation.getVacancyId() + " does not exist. Cannot update");
        }

        Log.infof("Updating existing Vacancy Number : %s", newVacancyReservation.getVacancyId());

        Vacancy vacancy = vacancyService.getVacancyById(newVacancyReservation.getVacancyId());

        FormData formData = vacancy.getFormData();

        if (formData.getReservation() == null) {
            ReservationDetails tmpReservationDetails = new ReservationDetails();
            formData.setReservation(tmpReservationDetails);
        }

        ReservationDetails reservationDetails = formData.getReservation();

        reservationDetails.setCategory(newVacancyReservation.getFormData().getReservation().getCategory());
        reservationDetails.setGender(newVacancyReservation.getFormData().getReservation().getGender());
        reservationDetails.setLanguage(newVacancyReservation.getFormData().getReservation().getLanguage());
        reservationDetails.setPwbd(newVacancyReservation.getFormData().getReservation().getPwbd());
        reservationDetails.setAlc(newVacancyReservation.getFormData().getReservation().getAlc());
        Vacancy response = vacancyService.updateVacancy(vacancy);
        GraphQLLogHelper.logResponse("updateVacancyReservation", response);
        return response;
    }

}
