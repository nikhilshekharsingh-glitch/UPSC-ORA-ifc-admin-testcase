package in.nic.upscora.graphql.ifc_admin.request;

import org.eclipse.microprofile.graphql.DefaultValue;
import org.eclipse.microprofile.graphql.NonNull;

import com.fasterxml.jackson.annotation.JsonFormat;

import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import io.smallrye.graphql.api.Nullable;
import lombok.Data;

@Data
public class VacancyInput {

    @NonNull
    private String id;
    @NonNull
    private String vacancyNumber;

    private String ministry;
    private String department;
    private String organization;
    private String postName;
    private Integer noOfPosts;

    // "openingDate": ""
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en-IN", timezone = "IST")
    private String openingDate;
    // "closingDate": "28/02/2026 22:47"
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en-IN", timezone = "IST")
    private String closingDate;
    // "ageCalculationDate": "01/03/2026"
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en-IN", timezone = "IST")
    private String ageCalculationDate;
    // "experienceCalculationDate": "01/02/2026"

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en-IN", timezone = "IST")
    private String experienceCalculationDate;
    private String fileNo;
    private String advertisementId;
    private String advertisementNo;
    private String createdBy;
    private String section;

    @Nullable
    @DefaultValue("false")
    private Boolean detailsFilled;

    @Nullable
    private Boolean deployedInStaging;

    @Nullable
    private Boolean deployedInProd;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm", locale = "en-IN", timezone = "IST")
    private String printingDate;
    private FormData formData;

}
