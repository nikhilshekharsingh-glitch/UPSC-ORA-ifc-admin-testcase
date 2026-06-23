package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.reservationdetails;

import java.util.List;
import lombok.Data;


@Data
public class PersonsWithDisabilityReservation {

    private boolean enabled;
    private Integer totalPosts;
    private Integer backlogPosts;
    private boolean backlogCheck;
    private boolean categorySplit;
    private List<ReservedPosts> posts;
    private String remarks;
    
}
