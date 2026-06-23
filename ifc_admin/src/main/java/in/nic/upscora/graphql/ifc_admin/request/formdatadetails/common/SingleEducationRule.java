package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common;

import java.util.List;

import org.eclipse.microprofile.graphql.DefaultValue;

import io.smallrye.graphql.api.Nullable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SingleEducationRule {

    private String ruleId;
    private String type;
    private String requirementType;
    private List<String> notes;
    private List<String> degreeLevel;
    private List<String> degreeName;
    private String passOutYear;
    private List<String> subject;
    private List<SubjectSpecialization> subjectSpecializations;
    private List<String> universities;
    private List<String> registeredWith;
    private String division;
    private List<ResultDetail> resultDetails;
    private List<String> certificateName;
    private List<String> issuingAuthority;
    private Integer validityMonths;
    private Integer validityYears;
    private Integer durationYears;
    private Integer durationMonths;
    private Integer durationDays;
    private List<String> instituteName;
    private List<String> diplomaName;

    @Nullable
    @DefaultValue("false")
    private boolean requiresDocument;

    private String documentRequirementType;
    private List<Experience> experienceDetails;
    private List<String> employmentTypes;
    private List<String> organizationTypes;
    private Integer minCount;
    private String natureInputMode;
    private List<String> natureOptions;
    private List<String> kindOfAuthorship;

}
