package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common;

import java.util.List;
import lombok.Data;


@Data
public class CombinedEducationRule {

    private String id;
    private String condition;
    private List<Object> rules;

}
