package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.testcenterdetails;

import java.util.List;

import lombok.Data;


@Data
public class TestCenterDetails {

    private boolean enabled;
    private List<String> centers;
    private boolean allowPreference;
    private Integer maxPreferences;
    private String remarks;

}
