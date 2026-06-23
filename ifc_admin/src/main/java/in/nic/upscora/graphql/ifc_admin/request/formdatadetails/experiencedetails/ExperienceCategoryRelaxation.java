package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.experiencedetails;

import java.util.List;
import lombok.Data;

@Data
public class ExperienceCategoryRelaxation {

    private boolean enabled;
    private List<ExperienceCategoryRelaxationValue> values;

}
