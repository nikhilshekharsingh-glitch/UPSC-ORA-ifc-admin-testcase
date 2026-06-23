package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.postdescription;

import java.util.List;
import lombok.Data;


@Data
public class PostDescription {

    private boolean enabled;
    private List<String> selected;
    private List<PostDetails> details;

}
