package in.nic.upscora.graphql.ifc_admin.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancyInput;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.http.HttpServerRequest;

@ExtendWith(MockitoExtension.class)
class VacancyGraphQLResourceTest {

    @Mock
    private VacancyService vacancyService;

    @Mock
    private RoutingContext routingContext;

    @Mock
    private HttpServerRequest httpServerRequest;

    @Mock
    private VacancyInput vacancyInput;

    @InjectMocks
    private VacancyGraphQLResource resource;

    private Vacancy sampleVacancy;

    @BeforeEach
    void setUp() {
        sampleVacancy = new Vacancy();
        sampleVacancy.setVacancyId("VAC-101");
        sampleVacancy.setVacancyNumber("VNUM-999");
        sampleVacancy.setDetailsFilled(false);
        sampleVacancy.setFileNo("FILE-101");
    }

    // =========================================================================
    // 1. QUERY METHODS & VERTYX CORE ROLE MATCHING
    // =========================================================================

    @Test
    void testGetAllVacancies() {
        List<Vacancy> list = new ArrayList<>();
        list.add(sampleVacancy);
        when(vacancyService.getAllVacancies()).thenReturn(list);

        List<Vacancy> res = resource.getAllVacancies();
        assertEquals(1, res.size());
    }

    @Test
    void testGetLiveVacancies_RoutingContextNull() {
        VacancyGraphQLResource rawResource = new VacancyGraphQLResource(vacancyService, null);
        when(vacancyService.getLiveVacancies(null)).thenReturn(new ArrayList<>());
        
        List<Vacancy> res = rawResource.getLiveVacancies();
        assertNotNull(res);
    }

    @Test
    void testGetLiveVacancies_WithStagingRole() {
        when(routingContext.request()).thenReturn(httpServerRequest);
        when(httpServerRequest.getHeader("x-user-role")).thenReturn("staging");
        when(vacancyService.getLiveVacancies("staging")).thenReturn(new ArrayList<>());

        List<Vacancy> res = resource.getLiveVacancies();
        assertNotNull(res);
    }

    @Test
    void testGetLiveVacancies_WithTestingRole() {
        when(routingContext.request()).thenReturn(httpServerRequest);
        when(httpServerRequest.getHeader("x-user-role")).thenReturn("testing");
        when(vacancyService.getLiveVacancies("testing")).thenReturn(null);

        List<Vacancy> res = resource.getLiveVacancies();
        assertNull(res);
    }

    @Test
    void testStandardQueries() {
        when(vacancyService.getVacanciesDeployedInStagingNotProd()).thenReturn(new ArrayList<>());
        assertNotNull(resource.getVacanciesDeployedInStagingNotProd());

        when(vacancyService.getVacanciesByUsername("user")).thenReturn(new ArrayList<>());
        assertNotNull(resource.getVacanciesByUsername("user"));

        when(vacancyService.getVacanciesBySection("sec")).thenReturn(new ArrayList<>());
        assertNotNull(resource.getVacanciesBySection("sec"));

        when(vacancyService.getVacanciesByUsernameAndSection("user", "sec")).thenReturn(new ArrayList<>());
        assertNotNull(resource.getVacanciesByUsernameAndSection("user", "sec"));

        when(vacancyService.getAllClosedVacancy()).thenReturn(new ArrayList<>());
        assertNotNull(resource.getAllClosedVacancy());

        when(vacancyService.getAllVacancyByAdvertisement("AD-01")).thenReturn(new ArrayList<>());
        assertNotNull(resource.getAllVacancyByAdvertisement("AD-01"));

        when(vacancyService.getVacancyById("ID-1")).thenReturn(sampleVacancy);
        assertNotNull(resource.getVacancy("ID-1"));
    }

    // =========================================================================
    // 2. MUTATION MARK METHODS (PROD / STAGING)
    // =========================================================================

    @Test
    void testMarkVacancyDeployedInProd_SuccessAndNullThrows() {
        when(vacancyService.markVacancyDeployedInProd("ID", "NUM")).thenReturn(sampleVacancy);
        assertNotNull(resource.markVacancyDeployedInProd("ID", "NUM"));

        when(vacancyService.markVacancyDeployedInProd("ID", "NUM")).thenReturn(null);
        assertThrows(AppException.class, () -> resource.markVacancyDeployedInProd("ID", "NUM"));
    }

    @Test
    void testMarkVacancyDeployedInStaging_SuccessAndNullThrows() {
        when(vacancyService.markVacancyDeployedInStaging("ID", "NUM")).thenReturn(sampleVacancy);
        assertNotNull(resource.markVacancyDeployedInStaging("ID", "NUM"));

        when(vacancyService.markVacancyDeployedInStaging("ID", "NUM")).thenReturn(null);
        assertThrows(AppException.class, () -> resource.markVacancyDeployedInStaging("ID", "NUM"));
    }

    @Test
    void testMarkVacancyDeployedByNumOverloads() {
        when(vacancyService.markVacancyDeployedInProd(null, "NUM")).thenReturn(sampleVacancy);
        assertNotNull(resource.markVacancyDeployedInProd("NUM"));

        when(vacancyService.markVacancyDeployedInStaging(null, "NUM")).thenReturn(sampleVacancy);
        assertNotNull(resource.markVacancyDeployedInStaging("NUM"));
    }

    // =========================================================================
    // 3. CREATE VACANCY FLOWS (FULL & INPUT VALIDATIONS)
    // =========================================================================

    @Test
    void testCreateVacancy_ValidationDetailsFilledThrows() {
        when(vacancyInput.getDetailsFilled()).thenReturn(true);
        assertThrows(AppException.class, () -> resource.createVacancy(vacancyInput));
    }

    @Test
    void testCreateVacancy_ValidationFileNoExistsThrows() {
        when(vacancyInput.getId()).thenReturn("ID-NEW");
        when(vacancyInput.getFileNo()).thenReturn("FILE-123");
        when(vacancyInput.getDetailsFilled()).thenReturn(false);
        when(vacancyService.vacancyFileNoExists("FILE-123")).thenReturn(true);

        assertThrows(AppException.class, () -> resource.createVacancy(vacancyInput));
    }

    @Test
    void testCreateVacancy_ValidationIdExistsThrows() {
        when(vacancyInput.getId()).thenReturn("ID-EXISTS");
        when(vacancyInput.getFileNo()).thenReturn("FILE-NEW");
        when(vacancyInput.getDetailsFilled()).thenReturn(false);
        
        when(vacancyService.vacancyFileNoExists("FILE-NEW")).thenReturn(false);
        when(vacancyService.vacancyIdExists("ID-EXISTS")).thenReturn(true);

        assertThrows(AppException.class, () -> resource.createVacancy(vacancyInput));
    }

    @Test
    void testCreateVacancy_SuccessFlow() {
        when(vacancyInput.getId()).thenReturn("ID-NEW");
        when(vacancyInput.getVacancyNumber()).thenReturn("V-NEW");
        when(vacancyInput.getFileNo()).thenReturn("FILE-NEW");
        when(vacancyInput.getDetailsFilled()).thenReturn(false);
        when(vacancyInput.getDeployedInStaging()).thenReturn(true);
        when(vacancyInput.getDeployedInProd()).thenReturn(false);
        
        when(vacancyService.vacancyFileNoExists("FILE-NEW")).thenReturn(false);
        when(vacancyService.vacancyIdExists("ID-NEW")).thenReturn(false);
        when(vacancyService.createVacancy(any(Vacancy.class))).thenReturn(sampleVacancy);

        Vacancy res = resource.createVacancy(vacancyInput);
        assertNotNull(res);
    }

    @Test
    void testCreateVacancy_GenericExceptionCatch() {
        when(vacancyInput.getId()).thenReturn("ID-NEW");
        when(vacancyInput.getFileNo()).thenReturn("FILE-EXCEPT");
        when(vacancyInput.getDetailsFilled()).thenReturn(false);
        when(vacancyService.vacancyFileNoExists("FILE-EXCEPT")).thenThrow(new RuntimeException("DB Down"));

        assertThrows(AppException.class, () -> resource.createVacancy(vacancyInput));
    }

    @Test
    void testCreateVacancyFull_NullAndBranchValidations() {
        assertThrows(AppException.class, () -> resource.createVacancyFull(null));

        Vacancy complexVacancy = new Vacancy();
        complexVacancy.setVacancyId("ID-COMP");
        complexVacancy.setVacancyNumber("VNUM-COMP");
        complexVacancy.setFileNo("FILE-COMP");
        complexVacancy.setDetailsFilled(false); 

        when(vacancyService.vacancyExists("VNUM-COMP")).thenReturn(true);
        assertThrows(AppException.class, () -> resource.createVacancyFull(complexVacancy));
    }

    @Test
    void testCreateVacancyFull_FileNoExistsThrows() {
        Vacancy complexVacancy = new Vacancy();
        complexVacancy.setVacancyId("ID-COMP2");
        complexVacancy.setVacancyNumber("VNUM-COMP2");
        complexVacancy.setFileNo("FILE-EXISTS");
        complexVacancy.setDetailsFilled(false);

        when(vacancyService.vacancyExists("VNUM-COMP2")).thenReturn(false);
        when(vacancyService.vacancyFileNoExists("FILE-EXISTS")).thenReturn(true);

        assertThrows(AppException.class, () -> resource.createVacancyFull(complexVacancy));
    }

    @Test
    void testCreateVacancyFull_SuccessFlow() {
        Vacancy complexVacancy = new Vacancy();
        complexVacancy.setVacancyId("ID-OK");
        complexVacancy.setVacancyNumber("VNUM-OK");
        complexVacancy.setFileNo("FILE-OK");
        complexVacancy.setDetailsFilled(false);

        when(vacancyService.vacancyExists("VNUM-OK")).thenReturn(false);
        when(vacancyService.vacancyFileNoExists("FILE-OK")).thenReturn(false);
        when(vacancyService.vacancyIdExists("ID-OK")).thenReturn(false);
        when(vacancyService.createVacancy(complexVacancy)).thenReturn(sampleVacancy);

        Vacancy res = resource.createVacancyFull(complexVacancy);
        assertNotNull(res);
    }

    @Test
    void testCreateVacancyFull_GenericException() {
        Vacancy cv = new Vacancy();
        cv.setVacancyNumber("V-ERR");
        when(vacancyService.vacancyExists("V-ERR")).thenThrow(new RuntimeException("Fatal"));
        assertThrows(AppException.class, () -> resource.createVacancyFull(cv));
    }

    // =========================================================================
    // 4. UPDATE & REFLECTIVE APPLIER FLOWS
    // =========================================================================

    @Test
    void testUpdateVacancyByVacancyNumber_EarlyReturnBranch() {
        when(vacancyInput.getVacancyNumber()).thenReturn("VNUM-999");
        when(vacancyService.vacancyExists("VNUM-999")).thenReturn(true);
        when(vacancyService.getVacancyByNumber("VNUM-999")).thenReturn(sampleVacancy);

        Vacancy res = resource.updateVacancyByVacancyNumber(vacancyInput);
        assertEquals("VNUM-999", res.getVacancyNumber());
    }

    @Test
    void testUpdateVacancyByVacancyNumber_NotExistsThrows() {
        when(vacancyInput.getVacancyNumber()).thenReturn("VNUM-NONE");
        when(vacancyService.vacancyExists("VNUM-NONE")).thenReturn(false);

        assertThrows(AppException.class, () -> resource.updateVacancyByVacancyNumber(vacancyInput));
    }

    @Test
    void testPerformVacancyUpdate_IdNotExistsThrows() {
        when(vacancyInput.getId()).thenReturn("NON-EXIST");
        when(vacancyService.vacancyIdExists("NON-EXIST")).thenReturn(false);

        assertThrows(AppException.class, () -> resource.updateVacancy(vacancyInput));
    }

    @Test
    void testUpdateVacancy_SuccessFlowWithFieldAppliers() {
        VacancyInput input = mock(VacancyInput.class);
        when(input.getId()).thenReturn("VAC-101");
        when(input.getAdvertisementId()).thenReturn("AD-ID");
        when(input.getAdvertisementNo()).thenReturn("AD-NO");
        when(input.getDeployedInStaging()).thenReturn(true);
        when(input.getDeployedInProd()).thenReturn(true);
        when(input.getMinistry()).thenReturn("MINISTRY");
        when(input.getDepartment()).thenReturn("DEPT");
        when(input.getOrganization()).thenReturn("ORG");
        when(input.getPostName()).thenReturn("POST");
        when(input.getNoOfPosts()).thenReturn(5);
        when(input.getFileNo()).thenReturn("FILE-NEW");
        when(input.getVacancyNumber()).thenReturn("VNUM-NEW");

        when(vacancyService.vacancyIdExists("VAC-101")).thenReturn(true);
        when(vacancyService.getVacancyById("VAC-101")).thenReturn(sampleVacancy);
        when(vacancyService.vacancyExists("VNUM-NEW")).thenReturn(false);
        when(vacancyService.updateVacancy(any(Vacancy.class))).thenReturn(sampleVacancy);

        Vacancy res = resource.updateVacancy(input);
        assertNotNull(res);
        
        Vacancy resId = resource.updateVacancyByVacancyId(input);
        assertNotNull(resId);
    }

    @Test
    void testUpdateVacancy_MismatchIdThrows() {
        Vacancy mismatchVacancy = new Vacancy();
        mismatchVacancy.setVacancyId("VAC-DIFFERENT");
        mismatchVacancy.setVacancyNumber("VNUM-999");

        when(vacancyInput.getId()).thenReturn("VAC-101");
        when(vacancyService.vacancyIdExists("VAC-101")).thenReturn(true);
        when(vacancyService.getVacancyById("VAC-101")).thenReturn(mismatchVacancy);

        assertThrows(AppException.class, () -> resource.updateVacancy(vacancyInput));
    }

    // =========================================================================
    // 5. RESOLVER BREAKING CASES (LINK, UNLINK, COMPLETE, DELETE)
    // =========================================================================

    @Test
    void testResolveVacancyByIdOrNumber_BothNullThrows() {
        assertThrows(AppException.class, () -> resource.completeVacancy(null, null));
    }

    @Test
    void testCompleteVacancy_SuccessAndToggleDetailsFilled() {
        when(vacancyService.getVacancyById("VAC-101")).thenReturn(sampleVacancy);
        when(vacancyService.updateVacancy(any(Vacancy.class))).thenReturn(sampleVacancy);

        Vacancy res = resource.completeVacancy("VAC-101", null);
        assertNotNull(res);
    }

    @Test
    void testCompleteVacancy_ByNumberSuccess() {
        when(vacancyService.getVacancyByNumber("VNUM-999")).thenReturn(sampleVacancy);
        when(vacancyService.updateVacancy(any(Vacancy.class))).thenReturn(sampleVacancy);

        Vacancy res = resource.completeVacancy(null, "VNUM-999");
        assertNotNull(res);
    }

    @Test
    void testLinkVacancy_CompleteFlow() {
        when(vacancyService.getVacancyById("VAC-101")).thenReturn(sampleVacancy);
        when(vacancyService.updateVacancy(any(Vacancy.class))).thenReturn(sampleVacancy);

        Vacancy res = resource.linkVacancy("VAC-101", null, "AD-ID", "AD-NUM");
        assertNotNull(res);
    }

    @Test
    void testLinkVacancy_AlreadyLinkedThrowsException() {
        Vacancy linkedVacancy = new Vacancy();
        linkedVacancy.setVacancyId("VAC-101");
        linkedVacancy.setVacancyNumber("VNUM-999");
        linkedVacancy.setAdvertisementId("EXISTING-AD");
        linkedVacancy.setAdvertisementNo("EXISTING-NUM");

        when(vacancyService.getVacancyById("VAC-101")).thenReturn(linkedVacancy);

        assertThrows(AppException.class, () -> resource.linkVacancy("VAC-101", null, "AD-ID", "AD-NUM"));
    }

    @Test
    void testUnlinkVacancy_CompleteFlow() {
        when(vacancyService.getVacancyById("VAC-101")).thenReturn(sampleVacancy);
        when(vacancyService.updateVacancy(any(Vacancy.class))).thenReturn(sampleVacancy);

        Vacancy res = resource.unlinkVacancy("VAC-101", null, "AD-ID", "AD-NUM");
        assertNotNull(res);
    }

    @Test
    void testDeleteVacancy_Flow() {
        when(vacancyService.getVacancyById("VAC-101")).thenReturn(sampleVacancy);
        doNothing().when(vacancyService).deleteVacancy(any(Vacancy.class));
        when(vacancyService.vacancyExists("VNUM-999")).thenReturn(false);
        when(vacancyService.vacancyIdExists("VAC-101")).thenReturn(false);

        boolean deleted = resource.deleteVacancy("VAC-101", "VNUM-999");
        assertTrue(deleted);
    }
}
