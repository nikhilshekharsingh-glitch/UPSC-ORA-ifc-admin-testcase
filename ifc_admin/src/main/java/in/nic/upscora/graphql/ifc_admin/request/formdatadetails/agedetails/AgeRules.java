package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails;

import java.util.List;

import org.eclipse.microprofile.graphql.DefaultValue;

import io.smallrye.graphql.api.Nullable;
import lombok.Data;

@Data
public class AgeRules {


    @Nullable
    @DefaultValue("false")
    private boolean enabled;
    private AgeRelaxationCombinationRules grouprules;
    private List<AgeRelaxationRule> singlerules;
    
}
