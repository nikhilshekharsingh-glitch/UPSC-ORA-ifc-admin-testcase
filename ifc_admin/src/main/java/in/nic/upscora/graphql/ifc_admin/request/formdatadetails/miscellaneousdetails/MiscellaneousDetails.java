package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.miscellaneousdetails;

import java.util.List;
import lombok.Data;


@Data
public class MiscellaneousDetails {

    private String customTitle;
    private boolean questionsEnabled;
    private List<Question> questions;
    
}
