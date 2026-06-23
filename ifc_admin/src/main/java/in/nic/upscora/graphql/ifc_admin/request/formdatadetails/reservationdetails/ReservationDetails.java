package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.reservationdetails;

import lombok.Data;

@Data
public class ReservationDetails {

    private CategoryReservation category;
    private PersonsWithDisabilityReservation pwbd;
    private LanguageReservation language;
    private GenderReservation gender;
    private AlcReservation alc;
    
}
