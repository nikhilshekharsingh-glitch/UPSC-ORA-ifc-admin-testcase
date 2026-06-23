package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails;

import java.util.List;

public class PersonsWithDisabilityCategories {
    private List<String> visualDisability;
    private List<String> hearingDisability;
    private List<String> locomotorDisability;
    private List<String> neurodevelopmentalIntellectualDisabilities;
    private List<String> multipleDisabilities;

    public List<String> getVisualDisability() {
        return visualDisability;
    }

    public void setVisualDisability(List<String> visualDisability) {
        this.visualDisability = visualDisability;
    }

    public List<String> getHearingDisability() {
        return hearingDisability;
    }

    public void setHearingDisability(List<String> hearingDisability) {
        this.hearingDisability = hearingDisability;
    }

    public List<String> getLocomotorDisability() {
        return locomotorDisability;
    }

    public void setLocomotorDisability(List<String> locomotorDisability) {
        this.locomotorDisability = locomotorDisability;
    }

    public List<String> getNeurodevelopmentalIntellectualDisabilities() {
        return neurodevelopmentalIntellectualDisabilities;
    }

    public void setNeurodevelopmentalIntellectualDisabilities(
            List<String> neurodevelopmentalIntellectualDisabilities) {
        this.neurodevelopmentalIntellectualDisabilities = neurodevelopmentalIntellectualDisabilities;
    }

    public List<String> getMultipleDisabilities() {
        return multipleDisabilities;
    }

    public void setMultipleDisabilities(List<String> multipleDisabilities) {
        this.multipleDisabilities = multipleDisabilities;
    }
}