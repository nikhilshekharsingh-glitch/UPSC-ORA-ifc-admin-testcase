package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common;

import java.util.List;

import lombok.Data;


@Data
public class SubjectSpecialization {

    private List<String> subject;
    private List<String> specialization;
    private List<String> mediumOfStudy;

}
