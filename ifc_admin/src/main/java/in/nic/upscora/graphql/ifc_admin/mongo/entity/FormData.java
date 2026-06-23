package in.nic.upscora.graphql.ifc_admin.mongo.entity;

import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails.AgeDetails;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.applicationfees.ApplicationFees;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.educationdetails.EducationDetails;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails.EligibilityDetails;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.experiencedetails.ExperienceDetails;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.miscellaneousdetails.MiscellaneousDetails;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.postdescription.PostDescription;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.reservationdetails.ReservationDetails;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.testcenterdetails.TestCenterDetails;
import lombok.Data;


@Data
public class FormData {
    
    private EligibilityDetails eligibility;
    private ReservationDetails reservation;
    private AgeDetails age;
    private EducationDetails education;
    private ExperienceDetails experience;
    private PostDescription postDescription;
    private ApplicationFees applicationFee;
    private TestCenterDetails testCenters;
    private MiscellaneousDetails miscellaneous;

}
