package in.nic.upscora.graphql.ifc_admin.request;

import org.eclipse.microprofile.graphql.NonNull;

import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import lombok.Data;

@Data
public class VacancySectionInput {
    
    @NonNull
    public String vacancyId;

    @NonNull
    public FormData formData;

}
