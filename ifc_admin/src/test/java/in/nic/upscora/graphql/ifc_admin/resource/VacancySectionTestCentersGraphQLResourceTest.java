package in.nic.upscora.graphql.ifc_admin.resource;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.testcenterdetails.TestCenterDetails;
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
class VacancySectionTestCentersGraphQLResourceTest {

    @Mock
    private VacancyService vacancyService;

    @InjectMocks
    private VacancySectionTestCentersGraphQLResource resource;

    private VacancySectionInput sectionInput;
    private Vacancy vacancy;
    private FormData formData;
    private TestCenterDetails testCenterDetails;

    @BeforeEach
    void setUp() {
        testCenterDetails = new TestCenterDetails();
        testCenterDetails.setEnabled(true);
        testCenterDetails.setAllowPreference(true);
        testCenterDetails.setMaxPreferences(3);

        formData = new FormData();
        formData.setTestCenters(testCenterDetails);

        vacancy = new Vacancy();
        vacancy.setVacancyId("V-1");
        vacancy.setFormData(formData);

        FormData inputFormData = new FormData();
        inputFormData.setTestCenters(testCenterDetails);

        sectionInput = new VacancySectionInput();
        sectionInput.setVacancyId("V-1");
        sectionInput.setFormData(inputFormData);
    }

    @Test
    void updateVacancyTestCenters_vacancyNotFound_throwsAppException() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(false);
        assertThrows(AppException.class, () -> resource.updateVacancyTestCenters(sectionInput));
        verify(vacancyService, never()).updateVacancy(any());
    }

    @Test
    void updateVacancyTestCenters_success() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyTestCenters(sectionInput));
    }

    @Test
    void updateVacancyTestCenters_whenTestCentersIsNull_createsNew() {
        formData.setTestCenters(null);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyTestCenters(sectionInput));
    }

    @Test
    void updateVacancyTestCenters_setsAllFields() {
        testCenterDetails.setMaxPreferences(5);
        testCenterDetails.setEnabled(false);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        resource.updateVacancyTestCenters(sectionInput);
        assertEquals(5, vacancy.getFormData().getTestCenters().getMaxPreferences());
        assertFalse(vacancy.getFormData().getTestCenters().isEnabled());
    }
}
