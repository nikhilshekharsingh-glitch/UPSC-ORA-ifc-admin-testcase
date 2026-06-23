package in.nic.upscora.graphql.ifc_admin.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.mongo.repository.VacancyRepository;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class VacancyService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VacancyService.class);

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    // --- Formatters ---
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // --- Role Constants ---
    private static final String ROLE_STAGING = "staging";
    private static final String ROLE_TESTING = "testing";

    // --- Cache Name ---
    private static final String CACHE_IFCADMIN = "ifcadmin";

    // --- Operations ---
    private static final String OP_GET_ALL = "getAllVacancies";
    private static final String OP_GET_BY_USERNAME = "getVacanciesByUsername";
    private static final String OP_GET_BY_SECTION = "getVacanciesBySection";
    private static final String OP_GET_BY_USER_SEC = "getVacanciesByUsernameAndSection";
    private static final String OP_GET_ALL_CLOSED = "getAllClosedVacancy";
    private static final String OP_GET_BY_AD_NO = "getAllVacancyByAdvertisement";
    private static final String OP_GET_LIVE = "getLiveVacancies";
    private static final String OP_GET_STAGING_NOT_PROD = "getVacanciesDeployedInStagingNotProd";
    private static final String OP_MARK_PROD = "markVacancyDeployedInProd";
    private static final String OP_MARK_STAGING = "markVacancyDeployedInStaging";
    private static final String OP_NOW_IST = "nowIst";
    private static final String OP_GET_BY_ID = "getVacancyById";
    private static final String OP_GET_BY_NUM = "getVacancyByNumber";
    private static final String OP_EXISTS_NUM = "vacancyExists";
    private static final String OP_EXISTS_FILE = "vacancyFileNoExists";
    private static final String OP_EXISTS_ID = "vacancyIdExists";
    private static final String OP_CREATE = "createVacancy";
    private static final String OP_UPDATE = "updateVacancy";
    private static final String OP_DELETE = "deleteVacancy";
    private static final String OP_CONV_DATE = "convertStringtoDate";
    private static final String OP_CONV_DATETIME = "convertStringtoDateTime";

    // --- Fields ---
    private static final String FLD_USERNAME = "username";
    private static final String FLD_SECTION = "section";
    private static final String FLD_AD_NO = "advertisementNo";
    private static final String FLD_TEST_USER = "testUser";
    private static final String FLD_USER_ROLE = "userRole";
    private static final String FLD_VACANCY_ID = "vacancyId";
    private static final String FLD_VACANCY_NUM = "vacancyNum";
    private static final String FLD_FILE_NO = "fileNo";
    private static final String FLD_DELETED = "deleted";
    private static final String FLD_DATE_INDIAN = "dateIndian";

    // --- Filter Stages ---
    private static final String STG_DETAILS_FILLED = "detailsFilled";
    private static final String STG_ADVERTISEMENT = "advertisement";
    private static final String STG_DATE_PRESENCE = "datePresence";
    private static final String STG_LIVE_WINDOW = "liveWindow";
    private static final String STG_STAGING_NOT_PROD = "deployedInStagingNotProd";

    // --- Logging Templates ---
    private static final String LOG_CLOSED_STATS = "getAllClosedVacancy: total={}, deployedInProd={}, nowIst={}";
    private static final String LOG_CLOSED_NOT_CLOSED = "Vacancy {} is deployed in prod but NOT closed. ClosingDate={}";
    private static final String LOG_CLOSED_RETURNING = "getAllClosedVacancy: returning {} closed vacancies";
    private static final String LOG_LIVE_CALLED = "getLiveVacancies called. userRole={}, totalVacancies={}";
    private static final String LOG_NO_VACANCIES = "No vacancies found in repository";
    private static final String LOG_STAGING_RET = "Staging-user flow returning {} records";
    private static final String LOG_TESTING_RET = "Testing-user flow returning {} records";
    private static final String LOG_NORMAL_FLOW = "Normal live vacancy flow using current IST time {}";
    private static final String LOG_FILTER_NULL = "After null filter: {}";
    private static final String LOG_FILTER_DETAILS = "After detailsFilled filter: {}";
    private static final String LOG_FILTER_AD = "After advertisement filter: {}";
    private static final String LOG_FILTER_DATES = "After opening/closing date presence filter: {}";
    private static final String LOG_FILTER_LIVE = "After live date window filter: {}";
    private static final String LOG_FILTER_STAG_NOT_PROD = "After deployedInStaging/notProd filter: {}";
    private static final String LOG_DROP_TESTING = "Testing-user flow dropped sample records: {}";
    private static final String LOG_DROP_STAGING = "Staging-user flow dropped sample records: {}";
    private static final String LOG_DROP_STAGE = "Stage {} dropped sample records: {}";
    private static final String LOG_CHECK_NUM = "Checking vacancy existence for vacancyNumber={}";
    private static final String LOG_RES_NUM = "Vacancy existence check result for vacancyNumber={}: {}";
    private static final String LOG_CHECK_FILE = "Checking vacancy existence for fileNo={}";
    private static final String LOG_RES_FILE = "Vacancy existence check result for fileNo={}: {}";
    private static final String FMT_VACANCY_SUMMARY = "vacancyId=%s, vacancyNumber=%s, detailsFilled=%s, advertisementId=%s, advertisementNo=%s, openingDate=%s, closingDate=%s, deployedInStaging=%s, deployedInProd=%s";

    private final VacancyRepository vacancyRepository;

    @CacheResult(cacheName = CACHE_IFCADMIN)
    public List<Vacancy> getAllVacancies() {
        GraphQLLogHelper.logRequest(OP_GET_ALL, GraphQLLogHelper.fields());
        List<Vacancy> response = vacancyRepository.findAllVacancies();
        GraphQLLogHelper.logResponse(OP_GET_ALL, response);
        return response;
    }

    public List<Vacancy> getVacanciesByUsername(String username) {
        GraphQLLogHelper.logRequest(OP_GET_BY_USERNAME, GraphQLLogHelper.fields(FLD_USERNAME, username));
        List<Vacancy> response = filterVacanciesByUsername(username, getAllVacancies());
        GraphQLLogHelper.logResponse(OP_GET_BY_USERNAME, response);
        return response;
    }

    public List<Vacancy> getVacanciesBySection(String section) {
        GraphQLLogHelper.logRequest(OP_GET_BY_SECTION, GraphQLLogHelper.fields(FLD_SECTION, section));
        List<Vacancy> response = filterVacanciesBySection(section, getAllVacancies());
        GraphQLLogHelper.logResponse(OP_GET_BY_SECTION, response);
        return response;
    }

    public List<Vacancy> getVacanciesByUsernameAndSection(String username, String section) {
        GraphQLLogHelper.logRequest(OP_GET_BY_USER_SEC,
                GraphQLLogHelper.fields(FLD_USERNAME, username, FLD_SECTION, section));
        List<Vacancy> response = getAllVacancies().stream()
                .filter(Objects::nonNull)
                .filter(vacancy -> matchesText(vacancy.getCreatedBy(), username))
                .filter(vacancy -> matchesText(vacancy.getSection(), section))
                .toList();
        GraphQLLogHelper.logResponse(OP_GET_BY_USER_SEC, response);
        return response;
    }

    public List<Vacancy> getAllClosedVacancy() {
        GraphQLLogHelper.logRequest(OP_GET_ALL_CLOSED, GraphQLLogHelper.fields());
        LocalDateTime nowIst = nowIst();
        List<Vacancy> allVacancies = getAllVacancies();

        int total = allVacancies == null ? 0 : allVacancies.size();
        long deployedInProdCount = allVacancies == null ? 0
                : allVacancies.stream().filter(Objects::nonNull).filter(Vacancy::isDeployedInProd).count();

        log.info(LOG_CLOSED_STATS, total, deployedInProdCount, nowIst);

        List<Vacancy> response = allVacancies == null ? List.of()
                : allVacancies.stream()
                        .filter(Objects::nonNull)
                        .filter(Vacancy::isDeployedInProd)
                        .filter(vacancy -> {
                            boolean isClosed = vacancy.getClosingDate() != null
                                    && vacancy.getClosingDate().isBefore(nowIst);
                            if (vacancy.isDeployedInProd() && !isClosed) {
                                log.debug(LOG_CLOSED_NOT_CLOSED, vacancy.getVacancyNumber(), vacancy.getClosingDate());
                            }
                            return isClosed;
                        })
                        .toList();

        log.info(LOG_CLOSED_RETURNING, response.size());
        GraphQLLogHelper.logResponse(OP_GET_ALL_CLOSED, response);
        return response;
    }

    public List<Vacancy> getAllVacancyByAdvertisement(String advertisementNo) {
        GraphQLLogHelper.logRequest(OP_GET_BY_AD_NO, GraphQLLogHelper.fields(FLD_AD_NO, advertisementNo));
        List<Vacancy> response = getAllVacancies().stream()
                .filter(Objects::nonNull)
                .filter(Vacancy::isDeployedInProd)
                .filter(vacancy -> matchesText(vacancy.getAdvertisementNo(), advertisementNo))
                .toList();
        GraphQLLogHelper.logResponse(OP_GET_BY_AD_NO, response);
        return response;
    }

    public List<Vacancy> getLiveVacancies() {
        GraphQLLogHelper.logRequest(OP_GET_LIVE, GraphQLLogHelper.fields(FLD_TEST_USER, false));
        List<Vacancy> response = getLiveVacancies((String) null);
        GraphQLLogHelper.logResponse(OP_GET_LIVE, response);
        return response;
    }

    public List<Vacancy> getLiveVacancies(boolean testUser) {
        GraphQLLogHelper.logRequest(OP_GET_LIVE, GraphQLLogHelper.fields(FLD_TEST_USER, testUser));
        List<Vacancy> response = getLiveVacancies(testUser ? ROLE_TESTING : null);
        GraphQLLogHelper.logResponse(OP_GET_LIVE, response);
        return response;
    }

    public List<Vacancy> getLiveVacancies(String userRole) {
        GraphQLLogHelper.logRequest(OP_GET_LIVE, GraphQLLogHelper.fields(FLD_USER_ROLE, userRole));
        List<Vacancy> allVacancies = getAllVacancies();
        int totalCount = allVacancies == null ? 0 : allVacancies.size();

        log.info(LOG_LIVE_CALLED, userRole, totalCount);

        if (allVacancies == null || allVacancies.isEmpty()) {
            log.warn(LOG_NO_VACANCIES);
            return List.of();
        }

        List<Vacancy> result;
        if (ROLE_STAGING.equalsIgnoreCase(userRole)) {
            result = processStagingVacancies(allVacancies);
        } else if (ROLE_TESTING.equalsIgnoreCase(userRole)) {
            result = processTestingVacancies(allVacancies);
        } else {
            result = processNormalLiveVacancies(allVacancies);
        }

        GraphQLLogHelper.logResponse(OP_GET_LIVE, result);
        return result;
    }

    // --- Extracted Processing Helpers for getLiveVacancies ---

    private List<Vacancy> processStagingVacancies(List<Vacancy> allVacancies) {
        List<Vacancy> filteredVacancies = allVacancies.stream()
                .filter(Objects::nonNull)
                .filter(Vacancy::isDeployedInStaging)
                .toList();
        log.info(LOG_STAGING_RET, filteredVacancies.size());
        logDroppedVacanciesForStagingFlow(allVacancies);
        return filteredVacancies;
    }

    private List<Vacancy> processTestingVacancies(List<Vacancy> allVacancies) {
        List<Vacancy> filteredVacancies = allVacancies.stream()
                .filter(Objects::nonNull)
                .filter(vacancy -> vacancy.isDeployedInStaging() && vacancy.isDeployedInProd())
                .toList();
        log.info(LOG_TESTING_RET, filteredVacancies.size());
        logDroppedVacanciesForTestingFlow(allVacancies);
        return filteredVacancies;
    }

    private List<Vacancy> processNormalLiveVacancies(List<Vacancy> allVacancies) {
        LocalDateTime nowIst = LocalDateTime.now(IST_ZONE);
        log.info(LOG_NORMAL_FLOW, nowIst);

        List<Vacancy> nonNullVacancies = allVacancies.stream().filter(Objects::nonNull).toList();
        log.info(LOG_FILTER_NULL, nonNullVacancies.size());

        List<Vacancy> detailsFilledVacancies = nonNullVacancies.stream().filter(Vacancy::isDetailsFilled).toList();
        log.info(LOG_FILTER_DETAILS, detailsFilledVacancies.size());
        logDroppedVacancies(STG_DETAILS_FILLED, nonNullVacancies, detailsFilledVacancies);

        List<Vacancy> advertisementReadyVacancies = detailsFilledVacancies.stream()
                .filter(v -> hasText(v.getAdvertisementId()) && hasText(v.getAdvertisementNo())).toList();
        log.info(LOG_FILTER_AD, advertisementReadyVacancies.size());
        logDroppedVacancies(STG_ADVERTISEMENT, detailsFilledVacancies, advertisementReadyVacancies);

        List<Vacancy> datedVacancies = advertisementReadyVacancies.stream()
                .filter(v -> v.getOpeningDate() != null && v.getClosingDate() != null).toList();
        log.info(LOG_FILTER_DATES, datedVacancies.size());
        logDroppedVacancies(STG_DATE_PRESENCE, advertisementReadyVacancies, datedVacancies);

        List<Vacancy> liveVacancies = datedVacancies.stream()
                .filter(v -> !nowIst.isBefore(v.getOpeningDate()) && !nowIst.isAfter(v.getClosingDate()))
                .sorted(Comparator.comparing(Vacancy::getOpeningDate))
                .toList();
        log.info(LOG_FILTER_LIVE, liveVacancies.size());
        logDroppedVacancies(STG_LIVE_WINDOW, datedVacancies, liveVacancies);

        return liveVacancies;
    }

    public List<Vacancy> getVacanciesDeployedInStagingNotProd() {
        GraphQLLogHelper.logRequest(OP_GET_STAGING_NOT_PROD, GraphQLLogHelper.fields());
        List<Vacancy> allVacancies = getAllVacancies();

        List<Vacancy> nonNullVacancies = allVacancies.stream().filter(Objects::nonNull).toList();
        log.info(LOG_FILTER_NULL, nonNullVacancies.size());

        List<Vacancy> deployedInStagingNotProdVacancies = nonNullVacancies.stream()
                .filter(v -> v.isDeployedInStaging() && !v.isDeployedInProd()).toList();
        log.info(LOG_FILTER_STAG_NOT_PROD, deployedInStagingNotProdVacancies.size());
        logDroppedVacancies(STG_STAGING_NOT_PROD, nonNullVacancies, deployedInStagingNotProdVacancies);

        List<Vacancy> detailsFilledVacancies = deployedInStagingNotProdVacancies.stream()
                .filter(Vacancy::isDetailsFilled).toList();
        log.info(LOG_FILTER_DETAILS, detailsFilledVacancies.size());
        logDroppedVacancies(STG_DETAILS_FILLED, deployedInStagingNotProdVacancies, detailsFilledVacancies);

        List<Vacancy> advertisementReadyVacancies = detailsFilledVacancies.stream()
                .filter(v -> hasText(v.getAdvertisementId()) && hasText(v.getAdvertisementNo())).toList();
        log.info(LOG_FILTER_AD, advertisementReadyVacancies.size());
        logDroppedVacancies(STG_ADVERTISEMENT, detailsFilledVacancies, advertisementReadyVacancies);

        GraphQLLogHelper.logResponse(OP_GET_STAGING_NOT_PROD, advertisementReadyVacancies);
        return advertisementReadyVacancies;
    }

    public Vacancy markVacancyDeployedInProd(String vacancyId, String vacancyNum) {
        GraphQLLogHelper.logRequest(OP_MARK_PROD,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum));
        Vacancy vacancy = resolveVacancy(vacancyId, vacancyNum);

        if (vacancy == null)
            return null;

        vacancy.setDeployedInProd(true);
        vacancy.setLastEditedAt(nowIst());
        Vacancy response = updateVacancy(vacancy);
        GraphQLLogHelper.logResponse(OP_MARK_PROD, response);
        return response;
    }

    public Vacancy markVacancyDeployedInStaging(String vacancyId, String vacancyNum) {
        GraphQLLogHelper.logRequest(OP_MARK_STAGING,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum));
        Vacancy vacancy = resolveVacancy(vacancyId, vacancyNum);

        if (vacancy == null)
            return null;

        vacancy.setDeployedInStaging(true);
        vacancy.setLastEditedAt(nowIst());
        Vacancy response = updateVacancy(vacancy);
        GraphQLLogHelper.logResponse(OP_MARK_STAGING, response);
        return response;
    }

    private Vacancy resolveVacancy(String vacancyId, String vacancyNum) {
        if (vacancyId != null)
            return getVacancyById(vacancyId);
        if (vacancyNum != null)
            return getVacancyByNumber(vacancyNum);
        return null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private boolean matchesText(String actual, String expected) {
        if (!hasText(actual) || !hasText(expected))
            return false;
        return actual.trim().equalsIgnoreCase(expected.trim());
    }

    private List<Vacancy> filterVacanciesByUsername(String username, List<Vacancy> vacancies) {
        if (vacancies == null || vacancies.isEmpty())
            return List.of();
        return vacancies.stream()
                .filter(Objects::nonNull)
                .filter(vacancy -> matchesText(vacancy.getCreatedBy(), username))
                .toList();
    }

    private List<Vacancy> filterVacanciesBySection(String section, List<Vacancy> vacancies) {
        if (vacancies == null || vacancies.isEmpty())
            return List.of();
        return vacancies.stream()
                .filter(Objects::nonNull)
                .filter(vacancy -> matchesText(vacancy.getSection(), section))
                .toList();
    }

    private void logDroppedVacanciesForTestingFlow(List<Vacancy> vacancies) {
        List<String> dropped = vacancies.stream()
                .filter(Objects::nonNull)
                .filter(v -> !v.isDeployedInStaging() || !v.isDeployedInProd())
                .limit(5)
                .map(this::vacancySummary)
                .toList();
        if (!dropped.isEmpty())
            log.info(LOG_DROP_TESTING, dropped);
    }

    private void logDroppedVacanciesForStagingFlow(List<Vacancy> vacancies) {
        List<String> dropped = vacancies.stream()
                .filter(Objects::nonNull)
                .filter(v -> !v.isDeployedInStaging())
                .limit(5)
                .map(this::vacancySummary)
                .toList();
        if (!dropped.isEmpty())
            log.info(LOG_DROP_STAGING, dropped);
    }

    private void logDroppedVacancies(String stage, List<Vacancy> before, List<Vacancy> after) {
        List<String> retainedIds = after.stream().map(this::vacancyIdentifier).filter(Objects::nonNull).toList();
        List<String> dropped = new ArrayList<>();

        for (Vacancy vacancy : before) {
            String vId = vacancyIdentifier(vacancy);
            if (vId != null && !retainedIds.contains(vId)) {
                dropped.add(vacancySummary(vacancy));
                if (dropped.size() == 5)
                    break;
            }
        }

        if (!dropped.isEmpty())
            log.info(LOG_DROP_STAGE, stage, dropped);
    }

    private String vacancyIdentifier(Vacancy vacancy) {
        if (vacancy == null)
            return null;
        if (hasText(vacancy.getVacancyId()))
            return vacancy.getVacancyId();
        if (hasText(vacancy.getVacancyNumber()))
            return vacancy.getVacancyNumber();
        return null;
    }

    private String vacancySummary(Vacancy vacancy) {
        return String.format(FMT_VACANCY_SUMMARY,
                vacancy.getVacancyId(), vacancy.getVacancyNumber(), vacancy.isDetailsFilled(),
                vacancy.getAdvertisementId(), vacancy.getAdvertisementNo(), vacancy.getOpeningDate(),
                vacancy.getClosingDate(), vacancy.isDeployedInStaging(), vacancy.isDeployedInProd());
    }

    public LocalDateTime nowIst() {
        GraphQLLogHelper.logRequest(OP_NOW_IST, GraphQLLogHelper.fields());
        LocalDateTime response = LocalDateTime.now(IST_ZONE);
        GraphQLLogHelper.logResponse(OP_NOW_IST, response);
        return response;
    }

    public Vacancy getVacancyById(String vacancyId) {
        GraphQLLogHelper.logRequest(OP_GET_BY_ID, GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId));
        Vacancy response = vacancyRepository.findByVacancyId(vacancyId);
        GraphQLLogHelper.logResponse(OP_GET_BY_ID, response);
        return response;
    }

    public Vacancy getVacancyByNumber(String vacancyNum) {
        GraphQLLogHelper.logRequest(OP_GET_BY_NUM, GraphQLLogHelper.fields(FLD_VACANCY_NUM, vacancyNum));
        Vacancy response = vacancyRepository.findByVacancyNumber(vacancyNum);
        GraphQLLogHelper.logResponse(OP_GET_BY_NUM, response);
        return response;
    }

    public boolean vacancyExists(String vacancyNumber) {
        GraphQLLogHelper.logRequest(OP_EXISTS_NUM, GraphQLLogHelper.fields(FLD_VACANCY_NUM, vacancyNumber));
        log.debug(LOG_CHECK_NUM, vacancyNumber);

        boolean exists = getAllVacancies().stream()
                .anyMatch(vacancy -> vacancyNumber.equals(vacancy.getVacancyNumber()));

        log.debug(LOG_RES_NUM, vacancyNumber, exists);
        GraphQLLogHelper.logResponse(OP_EXISTS_NUM, exists);
        return exists;
    }

    public boolean vacancyFileNoExists(String fileNo) {
        GraphQLLogHelper.logRequest(OP_EXISTS_FILE, GraphQLLogHelper.fields(FLD_FILE_NO, fileNo));
        log.debug(LOG_CHECK_FILE, fileNo);

        boolean exists = getAllVacancies().stream()
                .anyMatch(vacancy -> fileNo.equals(vacancy.getFileNo()));

        log.debug(LOG_RES_FILE, fileNo, exists);
        GraphQLLogHelper.logResponse(OP_EXISTS_FILE, exists);
        return exists;
    }

    public boolean vacancyIdExists(String vacancyId) {
        GraphQLLogHelper.logRequest(OP_EXISTS_ID, GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId));
        boolean exists = getAllVacancies().stream()
                .anyMatch(vacancy -> vacancyId.equals(vacancy.getVacancyId()));
        GraphQLLogHelper.logResponse(OP_EXISTS_ID, exists);
        return exists;
    }

    @CacheInvalidateAll(cacheName = CACHE_IFCADMIN)
    public Vacancy createVacancy(Vacancy vacancy) {
        GraphQLLogHelper.logRequest(OP_CREATE, vacancy);
        vacancyRepository.persist(vacancy);
        GraphQLLogHelper.logResponse(OP_CREATE, vacancy);
        return vacancy;
    }

    @CacheInvalidateAll(cacheName = CACHE_IFCADMIN)
    public Vacancy updateVacancy(Vacancy vacancy) {
        GraphQLLogHelper.logRequest(OP_UPDATE, vacancy);
        vacancyRepository.update(vacancy);
        Vacancy response = getVacancyByNumber(vacancy.getVacancyNumber());
        GraphQLLogHelper.logResponse(OP_UPDATE, response);
        return response;
    }

    @CacheInvalidateAll(cacheName = CACHE_IFCADMIN)
    public void deleteVacancy(Vacancy vacancy) {
        GraphQLLogHelper.logRequest(OP_DELETE, vacancy);
        vacancyRepository.delete(vacancy);
        GraphQLLogHelper.logResponse(OP_DELETE, GraphQLLogHelper.fields(
                FLD_DELETED, true,
                FLD_VACANCY_ID, vacancy == null ? null : vacancy.getVacancyId(),
                FLD_VACANCY_NUM, vacancy == null ? null : vacancy.getVacancyNumber()));
    }

    public LocalDate convertStringtoDate(String dateIndian) {
        GraphQLLogHelper.logRequest(OP_CONV_DATE, GraphQLLogHelper.fields(FLD_DATE_INDIAN, dateIndian));
        if (dateIndian == null || dateIndian.trim().isEmpty()) {
            GraphQLLogHelper.logResponse(OP_CONV_DATE, null);
            return null;
        }

        LocalDate response = LocalDate.parse(dateIndian, DATE_FORMATTER);
        GraphQLLogHelper.logResponse(OP_CONV_DATE, response);
        return response;
    }

    public LocalDateTime convertStringtoDateTime(String dateIndian) {
        GraphQLLogHelper.logRequest(OP_CONV_DATETIME, GraphQLLogHelper.fields(FLD_DATE_INDIAN, dateIndian));
        if (dateIndian == null || dateIndian.trim().isEmpty()) {
            GraphQLLogHelper.logResponse(OP_CONV_DATETIME, null);
            return null;
        }

        LocalDateTime response = LocalDateTime.parse(dateIndian, DATETIME_FORMATTER);
        GraphQLLogHelper.logResponse(OP_CONV_DATETIME, response);
        return response;
    }
}