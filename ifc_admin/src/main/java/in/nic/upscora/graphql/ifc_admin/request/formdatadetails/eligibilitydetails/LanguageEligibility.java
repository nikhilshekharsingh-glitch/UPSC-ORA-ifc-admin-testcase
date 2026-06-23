package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails;

import java.util.List;

import lombok.Data;


@Data
public class LanguageEligibility {

    private boolean enabled;
    private String type;
    private List<String> values;
    
}
