package in.nic.upscora.graphql.ifc_admin.resource;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails.EligibilityDetails;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VacancySectionEligitibilityGraphQLResourceTest {

    @Mock
    private VacancyService vacancyService;

    @InjectMocks
    private VacancySectionEligitibilityGraphQLResource resource;

    private VacancySectionInput sectionInput;
    private Vacancy vacancy;
    private FormData formData;
    private EligibilityDetails eligibilityDetails;

    @BeforeEach
    void setUp() {
        eligibilityDetails = new EligibilityDetails();
        eligibilityDetails.setStateSpecific(true);
        eligibilityDetails.setAlcApplicable(false);

        formData = new FormData();
        formData.setEligibility(eligibilityDetails);

        vacancy = new Vacancy();
        vacancy.setVacancyId("V-1");
        vacancy.setFormData(formData);

        FormData inputFormData = new FormData();
        inputFormData.setEligibility(eligibilityDetails);

        sectionInput = new VacancySectionInput();
        sectionInput.setVacancyId("V-1");
        sectionInput.setFormData(inputFormData);
    }

    @Test
    void updateVacancyEligibility_vacancyNotFound_throwsAppException() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(false);
        assertThrows(AppException.class, () -> resource.updateVacancyEligibility(sectionInput));
        verify(vacancyService, never()).updateVacancy(any());
    }

    @Test
    void updateVacancyEligibility_success() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyEligibility(sectionInput));
    }

    @Test
    void updateVacancyEligibility_whenEligibilityIsNull_createsNew() {
        formData.setEligibility(null);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyEligibility(sectionInput));
    }

    @Test
    void updateVacancyEligibility_setsAllFields() {
        eligibilityDetails.setAlcApplicable(true);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        resource.updateVacancyEligibility(sectionInput);
        assertTrue(vacancy.getFormData().getEligibility().isAlcApplicable());
    }
}
