package in.nic.upscora.graphql.ifc_admin.mongo.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.types.ObjectId;

import io.quarkus.mongodb.panache.common.MongoEntity;
import lombok.Data;

@Data
@MongoEntity(collection = "vacancy_2026")
public class Vacancy {

    @BsonId
    private ObjectId id;

    private String vacancyId;
    private String vacancyNumber;
    private String ministry;
    private String department;
    private String organization;
    private String postName;
    private Integer noOfPosts;
    // "openingDate": ""
    private LocalDateTime openingDate;
    // "closingDate": "28/02/2026 22:47"
    private LocalDateTime closingDate;
    // "ageCalculationDate": "01/03/2026"
    private LocalDate ageCalculationDate;
    // "experienceCalculationDate": "01/02/2026"
    private LocalDate experienceCalculationDate;
    private String fileNo;
    private String advertisementId;
    private String advertisementNo;
    private String createdBy;
    private String section;
    private boolean detailsFilled;
    private boolean deployedInStaging;
    private boolean deployedInProd;
    // "createdAt": "2026-02-01T17:18:19.665Z"
    private LocalDateTime createdAt;
    // "lastEditedAt": "2026-02-01T17:18:19.665Z"
    private LocalDateTime lastEditedAt;
    // "printingDate": "01/03/2026 22:48"
    private LocalDateTime printingDate;
    private FormData formData;

}
