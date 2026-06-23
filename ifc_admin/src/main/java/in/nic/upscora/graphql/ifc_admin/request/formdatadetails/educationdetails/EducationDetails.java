package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.educationdetails;

import lombok.Data;

@Data
public class EducationDetails {

    private EssentialEducation essential;
    private DesirableEducation desirable;
    
}
