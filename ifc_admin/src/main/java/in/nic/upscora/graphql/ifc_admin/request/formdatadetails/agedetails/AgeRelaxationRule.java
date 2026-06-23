package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails;

import java.util.List;

import lombok.Data;

@Data
public class AgeRelaxationRule {

    private String ruleId;
    private String type;
    private String typeId;
    private String typeName;
    private Integer relaxationYears;
    private Integer relaxationMonths;
    private List<String> notes;

}
