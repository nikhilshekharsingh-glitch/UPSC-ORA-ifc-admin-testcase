package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails;

import java.util.List;

import lombok.Data;

@Data
public class AgeRelaxationCombinationRules {

    private String ruleId;
    private String condition;
    private List<AgeRelaxationRule> singlerules;
    private List<AgeRelaxationCombinationRules> grouprules;
   

}
