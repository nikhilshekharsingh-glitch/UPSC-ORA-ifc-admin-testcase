package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails;

import lombok.Data;

@Data
public class AgeDetails {

   private boolean enabled;
   private Integer minAge;
   private Integer maxAge;
   private CategoryAgeLimits categoryWise;
   private AgeRelaxations relaxations;
   private AgeRules combinationRules;

}
