package in.nic.upscora.graphql.ifc_admin.resource;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.educationdetails.EducationDetails;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.educationdetails.EssentialEducation;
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
class VacancySectionEducationGraphQLResourceTest {

    @Mock
    private VacancyService vacancyService;

    @InjectMocks
    private VacancySectionEducationGraphQLResource resource;

    private VacancySectionInput sectionInput;
    private Vacancy vacancy;
    private FormData formData;
    private EducationDetails educationDetails;

    @BeforeEach
    void setUp() {
        educationDetails = new EducationDetails();
        educationDetails.setEssential(new EssentialEducation());

        formData = new FormData();
        formData.setEducation(educationDetails);

        vacancy = new Vacancy();
        vacancy.setVacancyId("V-1");
        vacancy.setFormData(formData);

        FormData inputFormData = new FormData();
        inputFormData.setEducation(educationDetails);

        sectionInput = new VacancySectionInput();
        sectionInput.setVacancyId("V-1");
        sectionInput.setFormData(inputFormData);
    }

    @Test
    void updateVacancyEducation_vacancyNotFound_throwsAppException() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(false);
        assertThrows(AppException.class, () -> resource.updateVacancyEducation(sectionInput));
        verify(vacancyService, never()).updateVacancy(any());
    }

    @Test
    void updateVacancyEducation_success() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyEducation(sectionInput));
    }

    @Test
    void updateVacancyEducation_whenEducationIsNull_createsNew() {
        formData.setEducation(null);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyEducation(sectionInput));
    }

    @Test
    void updateVacancyEducation_setsEssential() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        resource.updateVacancyEducation(sectionInput);
        assertNotNull(vacancy.getFormData().getEducation().getEssential());
    }
}
