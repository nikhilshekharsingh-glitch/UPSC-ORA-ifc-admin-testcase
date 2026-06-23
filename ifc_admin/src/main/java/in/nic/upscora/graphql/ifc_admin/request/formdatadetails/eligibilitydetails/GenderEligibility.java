package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails;

import java.util.List;

import lombok.Data;

@Data
public class GenderEligibility {

    private boolean enabled;
    private List<String> values;

}
