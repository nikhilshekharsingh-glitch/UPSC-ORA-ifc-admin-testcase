package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails;

import java.util.List;
import org.eclipse.microprofile.graphql.DefaultValue;
import io.smallrye.common.constraint.Nullable;
import lombok.Data;

@Data
public class AgeRelaxations {

    @Nullable
    @DefaultValue("false")
    private boolean enabled;
    private List<String> types;
    private AgeRelaxationCriteria pwbd;
    private AgeRelaxationCriteria governmentEmployee;
    private AgeRelaxationCriteria exServiceman;

}
