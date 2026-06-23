package in.nic.upscora.graphql.ifc_admin.resource;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.agedetails.AgeDetails;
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
class VacancySectionAgeGraphQLResourceTest {

    @Mock
    private VacancyService vacancyService;

    @InjectMocks
    private VacancySectionAgeGraphQLResource resource;

    private VacancySectionInput sectionInput;
    private Vacancy vacancy;
    private FormData formData;
    private AgeDetails ageDetails;

    @BeforeEach
    void setUp() {
        ageDetails = new AgeDetails();
        ageDetails.setEnabled(true);
        ageDetails.setMinAge(18);
        ageDetails.setMaxAge(35);

        formData = new FormData();
        formData.setAge(ageDetails);

        vacancy = new Vacancy();
        vacancy.setVacancyId("V-1");
        vacancy.setFormData(formData);

        FormData inputFormData = new FormData();
        inputFormData.setAge(ageDetails);

        sectionInput = new VacancySectionInput();
        sectionInput.setVacancyId("V-1");
        sectionInput.setFormData(inputFormData);
    }

    @Test
    void updateVacancyAgeRequirements_vacancyNotFound_throwsAppException() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(false);
        assertThrows(AppException.class, () -> resource.updateVacancyAgeRequirements(sectionInput));
        verify(vacancyService, never()).updateVacancy(any());
    }

    @Test
    void updateVacancyAgeRequirements_success_withExistingAgeDetails() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyAgeRequirements(sectionInput));
    }

    @Test
    void updateVacancyAgeRequirements_whenAgeIsNull_createsNew() {
        formData.setAge(null);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyAgeRequirements(sectionInput));
    }

    @Test
    void updateVacancyAgeRequirements_setsAllAgeFields() {
        ageDetails.setMinAge(21);
        ageDetails.setMaxAge(40);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        resource.updateVacancyAgeRequirements(sectionInput);
        assertEquals(21, vacancy.getFormData().getAge().getMinAge());
        assertEquals(40, vacancy.getFormData().getAge().getMaxAge());
    }
}
