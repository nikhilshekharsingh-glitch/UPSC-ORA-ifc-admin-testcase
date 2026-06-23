package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails;

import lombok.Data;

@Data
public class EligibilityDetails {

    private GenderEligibility gender;
    private CategoryEligibility category;
    private PersonsWithDisabilityEligibility pwbd;
    private LanguageEligibility language;
    private boolean stateSpecific;
    private String state;
    private boolean alcApplicable;

}
