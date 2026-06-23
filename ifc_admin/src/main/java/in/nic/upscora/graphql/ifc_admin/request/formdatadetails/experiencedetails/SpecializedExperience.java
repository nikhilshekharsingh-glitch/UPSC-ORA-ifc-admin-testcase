package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.experiencedetails;

import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common.EducationExperienceCriteria;
import lombok.Data;

@Data
public class SpecializedExperience {

    private boolean enabled;
    private EducationExperienceCriteria criteria;

}
