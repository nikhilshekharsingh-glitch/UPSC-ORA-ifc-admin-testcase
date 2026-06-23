package in.nic.upscora.graphql.ifc_admin.service;

import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.mongo.repository.VacancyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VacancyServiceTest {

    @Mock
    private VacancyRepository vacancyRepository;

    @InjectMocks
    private VacancyService vacancyService;

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-06-23T04:30:00Z"), IST_ZONE);

    private Vacancy vacancy1;
    private Vacancy vacancy2;
    private Vacancy vacancy3;

    @BeforeEach
    void setUp() {
        vacancy1 = new Vacancy();
        vacancy1.setVacancyId("V1");
        vacancy1.setVacancyNumber("VN1");
        vacancy1.setCreatedBy("arpit");
        vacancy1.setSection("age");
        vacancy1.setFileNo("F1");
        vacancy1.setAdvertisementId("AD1");
        vacancy1.setAdvertisementNo("ADNO1");

        vacancy2 = new Vacancy();
        vacancy2.setVacancyId("V2");
        vacancy2.setVacancyNumber("VN2");
        vacancy2.setCreatedBy("ravi");
        vacancy2.setSection("education");
        vacancy2.setFileNo("F2");

        vacancy3 = new Vacancy();
        vacancy3.setVacancyId("V3");
        vacancy3.setVacancyNumber("VN3");
        vacancy3.setCreatedBy("ARPIT");
        vacancy3.setSection("Age");
        vacancy3.setFileNo("F3");
    }

    @Nested
    class GetAllVacancies {

        @Test
        void returnsAllVacanciesFromRepository() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            List<Vacancy> result = vacancyService.getAllVacancies();
            assertEquals(2, result.size());
            verify(vacancyRepository, times(1)).findAllVacancies();
        }

        @Test
        void returnsEmptyListWhenRepositoryReturnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of());
            List<Vacancy> result = vacancyService.getAllVacancies();
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class FilterByUsernameOrSection {

        @Test
        void filtersByUsernameCaseInsensitive() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2, vacancy3));
            List<Vacancy> result = vacancyService.getVacanciesByUsername("arpit");
            assertEquals(2, result.size());
            assertTrue(result.contains(vacancy1));
            assertTrue(result.contains(vacancy3));
        }

        @Test
        void filtersByUsername_noMatch_returnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            List<Vacancy> result = vacancyService.getVacanciesByUsername("nobody");
            assertTrue(result.isEmpty());
        }

        @Test
        void filtersByUsername_nullUsername_returnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            List<Vacancy> result = vacancyService.getVacanciesByUsername(null);
            assertTrue(result.isEmpty());
        }

        @Test
        void filtersBySectionCaseInsensitive() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2, vacancy3));
            List<Vacancy> result = vacancyService.getVacanciesBySection("AGE");
            assertEquals(2, result.size());
        }

        @Test
        void filtersByUsernameAndSection_bothMatch() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2, vacancy3));
            List<Vacancy> result = vacancyService.getVacanciesByUsernameAndSection("arpit", "age");
            assertEquals(2, result.size());
        }

        @Test
        void filtersByUsernameAndSection_oneMismatch_excluded() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            List<Vacancy> result = vacancyService.getVacanciesByUsernameAndSection("arpit", "education");
            assertTrue(result.isEmpty());
        }

        @Test
        void handlesNullElementsInRepositoryListGracefully() {
            List<Vacancy> withNull = new ArrayList<>();
            withNull.add(vacancy1);
            withNull.add(null);
            when(vacancyRepository.findAllVacancies()).thenReturn(withNull);
            List<Vacancy> result = vacancyService.getVacanciesByUsername("arpit");
            assertEquals(1, result.size());
        }

        @Test
        void filtersByUsername_whenVacancyListIsEmpty_returnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(new ArrayList<>());
            List<Vacancy> result = vacancyService.getVacanciesByUsername("arpit");
            assertTrue(result.isEmpty());
        }

        @Test
        void filtersBySection_whenVacancyListIsEmpty_returnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(new ArrayList<>());
            List<Vacancy> result = vacancyService.getVacanciesBySection("age");
            assertTrue(result.isEmpty());
        }

        @Test
        void filtersBySection_nullSection_returnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            List<Vacancy> result = vacancyService.getVacanciesBySection(null);
            assertTrue(result.isEmpty());
        }

        @Test
        void filtersBySection_blankSection_returnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            List<Vacancy> result = vacancyService.getVacanciesBySection("   ");
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class GetAllClosedVacancy {

        @Test
        void returnsOnlyDeployedInProdAndClosed() {
            Vacancy closedInProd = new Vacancy();
            closedInProd.setVacancyNumber("CLOSED1");
            closedInProd.setDeployedInProd(true);
            closedInProd.setClosingDate(LocalDateTime.now(FIXED_CLOCK).minusDays(1));

            Vacancy openInProd = new Vacancy();
            openInProd.setVacancyNumber("OPEN1");
            openInProd.setDeployedInProd(true);
            openInProd.setClosingDate(LocalDateTime.now(FIXED_CLOCK).plusDays(1));

            Vacancy notInProd = new Vacancy();
            notInProd.setVacancyNumber("NOTPROD1");
            notInProd.setDeployedInProd(false);
            notInProd.setClosingDate(LocalDateTime.now(FIXED_CLOCK).minusDays(1));

            when(vacancyRepository.findAllVacancies())
                    .thenReturn(List.of(closedInProd, openInProd, notInProd));

            List<Vacancy> result = vacancyService.getAllClosedVacancy();
            assertEquals(1, result.size());
            assertEquals("CLOSED1", result.get(0).getVacancyNumber());
        }

        @Test
        void returnsEmpty_whenClosingDateIsNull() {
            Vacancy noClosingDate = new Vacancy();
            noClosingDate.setVacancyNumber("NODATE");
            noClosingDate.setDeployedInProd(true);
            noClosingDate.setClosingDate(null);

            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(noClosingDate));
            List<Vacancy> result = vacancyService.getAllClosedVacancy();
            assertTrue(result.isEmpty());
        }

        @Test
        void returnsEmpty_whenRepositoryReturnsEmptyList() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of());
            List<Vacancy> result = vacancyService.getAllClosedVacancy();
            assertTrue(result.isEmpty());
        }

        @Test
        void handlesNullsInVacancyList() {
            List<Vacancy> withNull = new ArrayList<>();
            withNull.add(null);
            Vacancy closed = new Vacancy();
            closed.setVacancyNumber("CLOSED_NULL_TEST");
            closed.setDeployedInProd(true);
            closed.setClosingDate(LocalDateTime.now(FIXED_CLOCK).minusDays(1));
            withNull.add(closed);
            when(vacancyRepository.findAllVacancies()).thenReturn(withNull);

            List<Vacancy> result = vacancyService.getAllClosedVacancy();
            assertEquals(1, result.size());
        }

        @Test
        void deployedInProd_butNotClosed_isExcluded_andLogged() {
            Vacancy openButInProd = new Vacancy();
            openButInProd.setVacancyNumber("OPEN_PROD");
            openButInProd.setDeployedInProd(true);
            openButInProd.setClosingDate(LocalDateTime.now(FIXED_CLOCK).plusDays(5));

            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(openButInProd));
            List<Vacancy> result = vacancyService.getAllClosedVacancy();
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class GetAllVacancyByAdvertisement {

        @Test
        void filtersByAdvertisementNo_onlyDeployedInProd() {
            vacancy1.setDeployedInProd(true);
            vacancy1.setAdvertisementNo("ADNO1");

            Vacancy notProd = new Vacancy();
            notProd.setAdvertisementNo("ADNO1");
            notProd.setDeployedInProd(false);

            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, notProd));
            List<Vacancy> result = vacancyService.getAllVacancyByAdvertisement("ADNO1");
            assertEquals(1, result.size());
            assertEquals("V1", result.get(0).getVacancyId());
        }

        @Test
        void noMatch_returnsEmpty() {
            vacancy1.setDeployedInProd(true);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            List<Vacancy> result = vacancyService.getAllVacancyByAdvertisement("UNKNOWN");
            assertTrue(result.isEmpty());
        }

        @Test
        void nullAdvertisementNo_onVacancy_isExcluded() {
            vacancy1.setDeployedInProd(true);
            vacancy1.setAdvertisementNo(null);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            List<Vacancy> result = vacancyService.getAllVacancyByAdvertisement("ADNO1");
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class GetLiveVacancies {

        @Test
        void noOverload_delegatesToUserRoleNull() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of());
            List<Vacancy> result = vacancyService.getLiveVacancies();
            assertTrue(result.isEmpty());
        }

        @Test
        void booleanOverload_true_routesToTestingFlow() {
            vacancy1.setDeployedInStaging(true);
            vacancy1.setDeployedInProd(true);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            List<Vacancy> result = vacancyService.getLiveVacancies(true);
            assertEquals(1, result.size());
            assertEquals("V1", result.get(0).getVacancyId());
        }

        @Test
        void booleanOverload_false_routesToNormalFlow() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of());
            List<Vacancy> result = vacancyService.getLiveVacancies(false);
            assertTrue(result.isEmpty());
        }

        @Test
        void emptyRepository_returnsEmptyImmediately() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of());
            List<Vacancy> result = vacancyService.getLiveVacancies("staging");
            assertTrue(result.isEmpty());
        }

        @Test
        void nullRepository_returnsEmptyImmediately() {
            when(vacancyRepository.findAllVacancies()).thenReturn(null);
            List<Vacancy> result = vacancyService.getLiveVacancies("staging");
            assertTrue(result.isEmpty());
        }

        @Test
        void stagingRole_returnsOnlyDeployedInStaging() {
            vacancy1.setDeployedInStaging(true);
            vacancy2.setDeployedInStaging(false);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            List<Vacancy> result = vacancyService.getLiveVacancies("staging");
            assertEquals(1, result.size());
            assertEquals("V1", result.get(0).getVacancyId());
        }

        @Test
        void stagingRole_isCaseInsensitive() {
            vacancy1.setDeployedInStaging(true);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            List<Vacancy> result = vacancyService.getLiveVacancies("STAGING");
            assertEquals(1, result.size());
        }

        @Test
        void stagingRole_allDropped_logsCorrectly() {
            vacancy1.setDeployedInStaging(false);
            vacancy2.setDeployedInStaging(false);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            List<Vacancy> result = vacancyService.getLiveVacancies("staging");
            assertTrue(result.isEmpty());
        }

        @Test
        void testingRole_requiresBothStagingAndProd() {
            vacancy1.setDeployedInStaging(true);
            vacancy1.setDeployedInProd(true);
            vacancy2.setDeployedInStaging(true);
            vacancy2.setDeployedInProd(false);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            List<Vacancy> result = vacancyService.getLiveVacancies("testing");
            assertEquals(1, result.size());
            assertEquals("V1", result.get(0).getVacancyId());
        }

        @Test
        void testingRole_allDropped_logsCorrectly() {
            vacancy1.setDeployedInStaging(false);
            vacancy1.setDeployedInProd(false);
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            List<Vacancy> result = vacancyService.getLiveVacancies("testing");
            assertTrue(result.isEmpty());
        }

        @Test
        void normalFlow_filtersDetailsFilled_advertisement_dates_andLiveWindow() {
            LocalDateTime now = LocalDateTime.now(FIXED_CLOCK);

            Vacancy liveVacancy = new Vacancy();
            liveVacancy.setVacancyId("LIVE1");
            liveVacancy.setDetailsFilled(true);
            liveVacancy.setAdvertisementId("AD1");
            liveVacancy.setAdvertisementNo("ADNO1");
            liveVacancy.setOpeningDate(now.minusDays(1));
            liveVacancy.setClosingDate(now.plusDays(1));

            Vacancy notDetailsFilled = new Vacancy();
            notDetailsFilled.setVacancyId("NODETAILS");
            notDetailsFilled.setDetailsFilled(false);

            Vacancy noAdvertisement = new Vacancy();
            noAdvertisement.setVacancyId("NOAD");
            noAdvertisement.setDetailsFilled(true);
            noAdvertisement.setAdvertisementId(null);
            noAdvertisement.setAdvertisementNo("ADNO2");

            Vacancy noDates = new Vacancy();
            noDates.setVacancyId("NODATES");
            noDates.setDetailsFilled(true);
            noDates.setAdvertisementId("AD3");
            noDates.setAdvertisementNo("ADNO3");
            noDates.setOpeningDate(null);
            noDates.setClosingDate(null);

            Vacancy notYetOpen = new Vacancy();
            notYetOpen.setVacancyId("FUTURE");
            notYetOpen.setDetailsFilled(true);
            notYetOpen.setAdvertisementId("AD4");
            notYetOpen.setAdvertisementNo("ADNO4");
            notYetOpen.setOpeningDate(now.plusDays(5));
            notYetOpen.setClosingDate(now.plusDays(10));

            Vacancy alreadyClosed = new Vacancy();
            alreadyClosed.setVacancyId("PAST");
            alreadyClosed.setDetailsFilled(true);
            alreadyClosed.setAdvertisementId("AD5");
            alreadyClosed.setAdvertisementNo("ADNO5");
            alreadyClosed.setOpeningDate(now.minusDays(10));
            alreadyClosed.setClosingDate(now.minusDays(5));

            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(
                    liveVacancy, notDetailsFilled, noAdvertisement, noDates, notYetOpen, alreadyClosed));

            List<Vacancy> result = vacancyService.getLiveVacancies("someOtherRole");
            assertEquals(1, result.size());
            assertEquals("LIVE1", result.get(0).getVacancyId());
        }

        @Test
        void normalFlow_sortsByOpeningDateAscending() {
            LocalDateTime now = LocalDateTime.now(FIXED_CLOCK);

            Vacancy later = new Vacancy();
            later.setVacancyId("LATER");
            later.setDetailsFilled(true);
            later.setAdvertisementId("AD1");
            later.setAdvertisementNo("ADNO1");
            later.setOpeningDate(now.minusDays(1));
            later.setClosingDate(now.plusDays(10));

            Vacancy earlier = new Vacancy();
            earlier.setVacancyId("EARLIER");
            earlier.setDetailsFilled(true);
            earlier.setAdvertisementId("AD2");
            earlier.setAdvertisementNo("ADNO2");
            earlier.setOpeningDate(now.minusDays(5));
            earlier.setClosingDate(now.plusDays(10));

            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(later, earlier));
            List<Vacancy> result = vacancyService.getLiveVacancies("normalRole");
            assertEquals(2, result.size());
            assertEquals("EARLIER", result.get(0).getVacancyId());
            assertEquals("LATER", result.get(1).getVacancyId());
        }

        @Test
        void normalFlow_onlyOpeningDate_null_isExcluded() {
            LocalDateTime now = LocalDateTime.now(FIXED_CLOCK);
            Vacancy v = new Vacancy();
            v.setVacancyId("ONLY_CLOSE");
            v.setDetailsFilled(true);
            v.setAdvertisementId("AD1");
            v.setAdvertisementNo("ADNO1");
            v.setOpeningDate(null);
            v.setClosingDate(now.plusDays(1));
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(v));
            List<Vacancy> result = vacancyService.getLiveVacancies("normal");
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class GetVacanciesDeployedInStagingNotProd {

        @Test
        void returnsOnlyStagingNotProd_withDetailsFilledAndAdvertisement() {
            Vacancy eligible = new Vacancy();
            eligible.setVacancyId("ELIGIBLE");
            eligible.setDeployedInStaging(true);
            eligible.setDeployedInProd(false);
            eligible.setDetailsFilled(true);
            eligible.setAdvertisementId("AD1");
            eligible.setAdvertisementNo("ADNO1");

            Vacancy alreadyInProd = new Vacancy();
            alreadyInProd.setVacancyId("INPROD");
            alreadyInProd.setDeployedInStaging(true);
            alreadyInProd.setDeployedInProd(true);
            alreadyInProd.setDetailsFilled(true);
            alreadyInProd.setAdvertisementId("AD2");
            alreadyInProd.setAdvertisementNo("ADNO2");

            Vacancy missingDetails = new Vacancy();
            missingDetails.setVacancyId("NODETAILS");
            missingDetails.setDeployedInStaging(true);
            missingDetails.setDeployedInProd(false);
            missingDetails.setDetailsFilled(false);

            when(vacancyRepository.findAllVacancies())
                    .thenReturn(List.of(eligible, alreadyInProd, missingDetails));
            List<Vacancy> result = vacancyService.getVacanciesDeployedInStagingNotProd();
            assertEquals(1, result.size());
            assertEquals("ELIGIBLE", result.get(0).getVacancyId());
        }

        @Test
        void emptyRepository_returnsEmpty() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of());
            List<Vacancy> result = vacancyService.getVacanciesDeployedInStagingNotProd();
            assertTrue(result.isEmpty());
        }

        @Test
        void missingAdvertisementId_isExcluded() {
            Vacancy noAd = new Vacancy();
            noAd.setVacancyId("NO_AD");
            noAd.setDeployedInStaging(true);
            noAd.setDeployedInProd(false);
            noAd.setDetailsFilled(true);
            noAd.setAdvertisementId(null);
            noAd.setAdvertisementNo("ADNO1");
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(noAd));
            List<Vacancy> result = vacancyService.getVacanciesDeployedInStagingNotProd();
            assertTrue(result.isEmpty());
        }

        @Test
        void nullsInList_areHandledGracefully() {
            List<Vacancy> withNull = new ArrayList<>();
            withNull.add(null);
            when(vacancyRepository.findAllVacancies()).thenReturn(withNull);
            List<Vacancy> result = vacancyService.getVacanciesDeployedInStagingNotProd();
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class MarkVacancyDeployed {

        @Test
        void markDeployedInProd_byVacancyId_updatesAndReturns() {
            when(vacancyRepository.findByVacancyId("V1")).thenReturn(vacancy1);
            when(vacancyRepository.findByVacancyNumber("VN1")).thenReturn(vacancy1);
            Vacancy result = vacancyService.markVacancyDeployedInProd("V1", null);
            assertNotNull(result);
            assertTrue(result.isDeployedInProd());
            assertNotNull(result.getLastEditedAt());
        }

        @Test
        void markDeployedInProd_byVacancyNumber_whenIdIsNull() {
            when(vacancyRepository.findByVacancyNumber("VN1")).thenReturn(vacancy1);
            Vacancy result = vacancyService.markVacancyDeployedInProd(null, "VN1");
            assertNotNull(result);
            assertTrue(result.isDeployedInProd());
        }

        @Test
        void markDeployedInProd_vacancyNotFound_returnsNull() {
            when(vacancyRepository.findByVacancyId("UNKNOWN")).thenReturn(null);
            Vacancy result = vacancyService.markVacancyDeployedInProd("UNKNOWN", null);
            assertNull(result);
        }

        @Test
        void markDeployedInProd_bothIdsNull_returnsNull() {
            Vacancy result = vacancyService.markVacancyDeployedInProd(null, null);
            assertNull(result);
        }

        @Test
        void markDeployedInStaging_byVacancyId_updatesAndReturns() {
            when(vacancyRepository.findByVacancyId("V1")).thenReturn(vacancy1);
            when(vacancyRepository.findByVacancyNumber("VN1")).thenReturn(vacancy1);
            Vacancy result = vacancyService.markVacancyDeployedInStaging("V1", null);
            assertNotNull(result);
            assertTrue(result.isDeployedInStaging());
        }

        @Test
        void markDeployedInStaging_vacancyNotFound_returnsNull() {
            when(vacancyRepository.findByVacancyId("UNKNOWN")).thenReturn(null);
            Vacancy result = vacancyService.markVacancyDeployedInStaging("UNKNOWN", null);
            assertNull(result);
        }

        @Test
        void markDeployedInStaging_bothIdsNull_returnsNull() {
            Vacancy result = vacancyService.markVacancyDeployedInStaging(null, null);
            assertNull(result);
        }

        @Test
        void markDeployedInStaging_byVacancyNumber_whenIdIsNull() {
            when(vacancyRepository.findByVacancyNumber("VN1")).thenReturn(vacancy1);
            Vacancy result = vacancyService.markVacancyDeployedInStaging(null, "VN1");
            assertNotNull(result);
            assertTrue(result.isDeployedInStaging());
        }
    }

    @Nested
    class GetVacancyByIdOrNumber {

        @Test
        void getVacancyById_delegatesToRepository() {
            when(vacancyRepository.findByVacancyId("V1")).thenReturn(vacancy1);
            Vacancy result = vacancyService.getVacancyById("V1");
            assertEquals(vacancy1, result);
        }

        @Test
        void getVacancyById_notFound_returnsNull() {
            when(vacancyRepository.findByVacancyId("UNKNOWN")).thenReturn(null);
            assertNull(vacancyService.getVacancyById("UNKNOWN"));
        }

        @Test
        void getVacancyByNumber_delegatesToRepository() {
            when(vacancyRepository.findByVacancyNumber("VN1")).thenReturn(vacancy1);
            Vacancy result = vacancyService.getVacancyByNumber("VN1");
            assertEquals(vacancy1, result);
        }

        @Test
        void getVacancyByNumber_notFound_returnsNull() {
            when(vacancyRepository.findByVacancyNumber("UNKNOWN")).thenReturn(null);
            assertNull(vacancyService.getVacancyByNumber("UNKNOWN"));
        }
    }

    @Nested
    class ExistenceChecks {

        @Test
        void vacancyExists_true_whenNumberMatches() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1, vacancy2));
            assertTrue(vacancyService.vacancyExists("VN1"));
        }

        @Test
        void vacancyExists_false_whenNoMatch() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            assertFalse(vacancyService.vacancyExists("UNKNOWN"));
        }

        @Test
        void vacancyFileNoExists_true_whenFileNoMatches() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            assertTrue(vacancyService.vacancyFileNoExists("F1"));
        }

        @Test
        void vacancyFileNoExists_false_whenNoMatch() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            assertFalse(vacancyService.vacancyFileNoExists("UNKNOWN"));
        }

        @Test
        void vacancyIdExists_true_whenIdMatches() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            assertTrue(vacancyService.vacancyIdExists("V1"));
        }

        @Test
        void vacancyIdExists_false_whenNoMatch() {
            when(vacancyRepository.findAllVacancies()).thenReturn(List.of(vacancy1));
            assertFalse(vacancyService.vacancyIdExists("UNKNOWN"));
        }
    }

    @Nested
    class CrudOperations {

        @Test
        void createVacancy_persistsAndReturnsSameInstance() {
            Vacancy result = vacancyService.createVacancy(vacancy1);
            verify(vacancyRepository, times(1)).persist(vacancy1);
            assertEquals(vacancy1, result);
        }

        @Test
        void updateVacancy_updatesAndFetchesByNumber() {
            when(vacancyRepository.findByVacancyNumber("VN1")).thenReturn(vacancy1);
            Vacancy result = vacancyService.updateVacancy(vacancy1);
            verify(vacancyRepository, times(1)).findByVacancyNumber("VN1");
            assertEquals(vacancy1, result);
        }

        @Test
        void deleteVacancy_callsRepositoryDelete() {
            vacancyService.deleteVacancy(vacancy1);
            verify(vacancyRepository, times(1)).delete(vacancy1);
        }

        @Test
        void deleteVacancy_handlesNullVacancyGracefully() {
            assertDoesNotThrow(() -> vacancyService.deleteVacancy(null));
        }
    }

    @Nested
    class DateConversion {

        @Test
        void convertStringtoDate_validInput_returnsParsedDate() {
            LocalDate result = vacancyService.convertStringtoDate("15/03/2026");
            assertEquals(LocalDate.of(2026, Month.MARCH, 15), result);
        }

        @Test
        void convertStringtoDate_null_returnsNull() {
            assertNull(vacancyService.convertStringtoDate(null));
        }

        @Test
        void convertStringtoDate_blank_returnsNull() {
            assertNull(vacancyService.convertStringtoDate("   "));
        }

        @Test
        void convertStringtoDate_invalidFormat_throwsDateTimeParseException() {
            assertThrows(java.time.format.DateTimeParseException.class,
                    () -> vacancyService.convertStringtoDate("2026-03-15"));
        }

        @Test
        void convertStringtoDateTime_validInput_returnsParsedDateTime() {
            LocalDateTime result = vacancyService.convertStringtoDateTime("15/03/2026 14:30");
            assertEquals(LocalDateTime.of(2026, Month.MARCH, 15, 14, 30), result);
        }

        @Test
        void convertStringtoDateTime_null_returnsNull() {
            assertNull(vacancyService.convertStringtoDateTime(null));
        }

        @Test
        void convertStringtoDateTime_blank_returnsNull() {
            assertNull(vacancyService.convertStringtoDateTime(""));
        }

        @Test
        void convertStringtoDateTime_invalidFormat_throwsDateTimeParseException() {
            assertThrows(java.time.format.DateTimeParseException.class,
                    () -> vacancyService.convertStringtoDateTime("invalid-date"));
        }
    }

    @Test
    void nowIst_returnsCurrentTimeInIstZone() {
        LocalDateTime result = vacancyService.nowIst();
        assertNotNull(result);
        assertTrue(result.getYear() >= 2026);
    }
}
