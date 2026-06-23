package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.experiencedetails;

import java.util.List;
import lombok.Data;

@Data
public class ExperienceDetails {

    private EssentialExperience essential;
    private DesirableExperience desirable;
    private SpecializedExperience specialized;
    private boolean rulesEnabled;
    private List<ExperienceQuestion> questions;
    private ExperienceCategoryRelaxation categoryRelaxation;
    private boolean additional;

}
