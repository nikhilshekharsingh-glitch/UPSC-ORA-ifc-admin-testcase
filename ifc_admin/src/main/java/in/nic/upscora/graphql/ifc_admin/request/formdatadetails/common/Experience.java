package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common;

import java.util.List;
import lombok.Data;


@Data
public class Experience {

    private List<String> fieldOfExperience;
    private List<String> kindOfExperience;
    private List<String> organizationTypes;

}
