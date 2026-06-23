package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.applicationfees;

import java.util.List;
import lombok.Data;

@Data
public class ApplicationFees {

    private boolean enabled;
    private String type;
    private List<CategoryGenderFees> categoryGenderWise;
    private String remarks;
}
