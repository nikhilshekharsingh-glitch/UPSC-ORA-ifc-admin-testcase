package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails;

import lombok.Data;

@Data
public class PersonsWithDisabilityEligibility {

    private boolean enabled;
    private PersonsWithDisabilityCategories categories;
    
}
