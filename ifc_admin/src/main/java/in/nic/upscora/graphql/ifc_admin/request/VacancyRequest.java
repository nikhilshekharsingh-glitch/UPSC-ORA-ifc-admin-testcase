package in.nic.upscora.graphql.ifc_admin.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class VacancyRequest {

    private String id;
    private String vacancyNumber;
    private String ministry;
    private String department;
    private String organization;
    private String postName;
    private Integer noOfPosts;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en-IN", timezone = "IST")
    private String openingDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en-IN", timezone = "IST")
    private String closingDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en-IN", timezone = "IST")
    private String ageCalculationDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en-IN", timezone = "IST")
    private String experienceCalculationDate;
    private String fileNo;
    private String advertisementId;
    private String advertisementNo;
    private Boolean detailsFilled;
    private Boolean deployedInStaging;
    private Boolean deployedInProd;






    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en-IN", timezone = "IST")
    private String printingDate;

}
