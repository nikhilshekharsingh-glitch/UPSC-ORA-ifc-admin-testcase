package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails;

import java.util.List;
import lombok.Data;


@Data
public class CategoryEligibility {

    private boolean enabled;
    private List<String> values;
    private boolean obcNclOnly;
    private boolean obcStateSpecific;
    private String obcState;
    
}
