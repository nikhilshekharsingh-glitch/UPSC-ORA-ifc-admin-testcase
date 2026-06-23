package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.educationdetails;

import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common.EducationExperienceCriteria;
import lombok.Data;

@Data
public class DesirableEducation {

    private boolean enabled;
    private EducationExperienceCriteria criteria;
    
}
