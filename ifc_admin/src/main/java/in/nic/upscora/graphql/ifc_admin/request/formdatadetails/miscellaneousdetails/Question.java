package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.miscellaneousdetails;

import java.util.List;

import lombok.Data;

@Data
public class Question {

    private String questionId;
    private String requirementType;
    private String questionText;
    private String answerType;
    private List<String> optionsList;
    private List<String> acceptableAnswers;
    private boolean requiresDocument;
    private String documentRequirementType;
    private String requiredDocumentName;
    private List<String> notes;

}