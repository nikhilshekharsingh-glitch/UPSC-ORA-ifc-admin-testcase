package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.reservationdetails;

import java.util.List;

import lombok.Data;


@Data
public class LanguageReservation {

    private boolean enabled;
    private List<ReservedPosts> posts;
    
}
