package in.nic.upscora.graphql.ifc_admin.resource;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancySectionInput;
import in.nic.upscora.graphql.ifc_admin.request.formdatadetails.postdescription.PostDescription;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VacancySectionPostDescriptionGraphQLResourceTest {

    @Mock
    private VacancyService vacancyService;

    @InjectMocks
    private VacancySectionPostDescriptionGraphQLResource resource;

    private VacancySectionInput sectionInput;
    private Vacancy vacancy;
    private FormData formData;
    private PostDescription postDescription;

    @BeforeEach
    void setUp() {
        postDescription = new PostDescription();
        postDescription.setEnabled(true);
        postDescription.setSelected(List.of("Post A"));

        formData = new FormData();
        formData.setPostDescription(postDescription);

        vacancy = new Vacancy();
        vacancy.setVacancyId("V-1");
        vacancy.setFormData(formData);

        FormData inputFormData = new FormData();
        inputFormData.setPostDescription(postDescription);

        sectionInput = new VacancySectionInput();
        sectionInput.setVacancyId("V-1");
        sectionInput.setFormData(inputFormData);
    }

    @Test
    void updateVacancyPostDescription_vacancyNotFound_throwsAppException() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(false);
        assertThrows(AppException.class, () -> resource.updateVacancyPostDescription(sectionInput));
        verify(vacancyService, never()).updateVacancy(any());
    }

    @Test
    void updateVacancyPostDescription_success() {
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyPostDescription(sectionInput));
    }

    @Test
    void updateVacancyPostDescription_whenPostDescIsNull_createsNew() {
        formData.setPostDescription(null);
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        assertNotNull(resource.updateVacancyPostDescription(sectionInput));
    }

    @Test
    void updateVacancyPostDescription_setsAllFields() {
        postDescription.setSelected(List.of("Post B"));
        when(vacancyService.vacancyIdExists("V-1")).thenReturn(true);
        when(vacancyService.getVacancyById("V-1")).thenReturn(vacancy);
        when(vacancyService.updateVacancy(vacancy)).thenReturn(vacancy);
        resource.updateVacancyPostDescription(sectionInput);
        assertEquals(List.of("Post B"), vacancy.getFormData().getPostDescription().getSelected());
    }
}
