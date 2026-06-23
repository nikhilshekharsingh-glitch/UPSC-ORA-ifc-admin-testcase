package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.reservationdetails;

import java.util.List;

import lombok.Data;


@Data
public class CategoryReservation {

    private boolean enabled;
    private boolean genderWiseSplit;
    private List<ReservedPosts> posts;
    private Integer total;
    
}
