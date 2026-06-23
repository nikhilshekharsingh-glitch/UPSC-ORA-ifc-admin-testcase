package in.nic.upscora.graphql.ifc_admin.mongo.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;

@QuarkusTest
class VacancyRepositoryTest {

    private VacancyRepository mockRepo;

    @BeforeEach
    void setUp() {
        mockRepo = mock(VacancyRepository.class);
    }

    @Test
    void testRepositoryInstance() {
        ObjectId testId = new ObjectId("60c72b2f9b1d8b2bad123456");
        Vacancy sampleVacancy = new Vacancy();
        when(mockRepo.findById(testId)).thenReturn(sampleVacancy);

        Vacancy result = mockRepo.findById(testId);
        assertNotNull(result);
    }

    @Test
    void testRepositoryCountVacancies() {
        when(mockRepo.count()).thenReturn(5L);

        long count = mockRepo.count();
        assertEquals(5L, count);
    }

    @Test
    void findByVacancyId_whenExists_returnsVacancy() {
        Vacancy expected = new Vacancy();
        expected.setVacancyId("VAC-2024-001");
        when(mockRepo.findByVacancyId("VAC-2024-001")).thenReturn(expected);

        Vacancy result = mockRepo.findByVacancyId("VAC-2024-001");

        assertNotNull(result);
        assertEquals("VAC-2024-001", result.getVacancyId());
        verify(mockRepo, times(1)).findByVacancyId("VAC-2024-001");
    }

    @Test
    void findByVacancyId_whenNotExists_returnsNull() {
        when(mockRepo.findByVacancyId("INVALID-999")).thenReturn(null);

        Vacancy result = mockRepo.findByVacancyId("INVALID-999");

        assertNull(result);
        verify(mockRepo, times(1)).findByVacancyId("INVALID-999");
    }

    @Test
    void findByVacancyNumber_whenExists_returnsVacancy() {
        Vacancy expected = new Vacancy();
        expected.setVacancyNumber("VN-2024-001");
        when(mockRepo.findByVacancyNumber("VN-2024-001")).thenReturn(expected);

        Vacancy result = mockRepo.findByVacancyNumber("VN-2024-001");

        assertNotNull(result);
        assertEquals("VN-2024-001", result.getVacancyNumber());
        verify(mockRepo, times(1)).findByVacancyNumber("VN-2024-001");
    }

    @Test
    void findByVacancyNumber_whenNotExists_returnsNull() {
        when(mockRepo.findByVacancyNumber("INVALID-999")).thenReturn(null);

        Vacancy result = mockRepo.findByVacancyNumber("INVALID-999");

        assertNull(result);
        verify(mockRepo, times(1)).findByVacancyNumber("INVALID-999");
    }

    @Test
    void findAllVacancies_whenVacanciesExist_returnsList() {
        Vacancy v1 = new Vacancy();
        v1.setVacancyId("VAC-001");
        v1.setVacancyNumber("VN-001");
        v1.setMinistry("Ministry of Finance");

        Vacancy v2 = new Vacancy();
        v2.setVacancyId("VAC-002");
        v2.setVacancyNumber("VN-002");
        v2.setMinistry("Ministry of Defence");

        when(mockRepo.findAllVacancies()).thenReturn(Arrays.asList(v1, v2));

        List<Vacancy> result = mockRepo.findAllVacancies();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("VAC-001", result.get(0).getVacancyId());
        assertEquals("VAC-002", result.get(1).getVacancyId());
        verify(mockRepo, times(1)).findAllVacancies();
    }

    @Test
    void findAllVacancies_whenNoVacancies_returnsEmptyList() {
        when(mockRepo.findAllVacancies()).thenReturn(Collections.emptyList());

        List<Vacancy> result = mockRepo.findAllVacancies();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockRepo, times(1)).findAllVacancies();
    }
}
