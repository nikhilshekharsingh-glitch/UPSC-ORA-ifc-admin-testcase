package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common;

import java.util.List;
import lombok.Data;

@Data
public class EducationExperienceCriteria {

    private String ruleId;
    private String condition;
    private List<GroupEducationRule> grouprules;
    private List<SingleEducationRule> singlerules;

}
