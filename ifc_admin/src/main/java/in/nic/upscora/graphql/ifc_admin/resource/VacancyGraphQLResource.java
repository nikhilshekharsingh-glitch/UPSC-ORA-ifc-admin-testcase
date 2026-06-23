package in.nic.upscora.graphql.ifc_admin.resource;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;
import org.eclipse.microprofile.graphql.NonNull;
import org.eclipse.microprofile.graphql.Query;

import in.nic.upscora.graphql.ifc_admin.exception.AppException;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.FormData;
import in.nic.upscora.graphql.ifc_admin.mongo.entity.Vacancy;
import in.nic.upscora.graphql.ifc_admin.request.VacancyInput;
import in.nic.upscora.graphql.ifc_admin.service.VacancyService;
import in.nic.upscora.graphql.ifc_admin.util.GraphQLLogHelper;
import io.micrometer.core.annotation.Timed;
import io.quarkus.logging.Log;
import io.vertx.ext.web.RoutingContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@GraphQLApi
@RequiredArgsConstructor
public class VacancyGraphQLResource {

    private final VacancyService vacancyService;
    private final RoutingContext routingContext;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // --- Header & Role Constants ---
    private static final String HEADER_USER_ROLE = "x-user-role";
    private static final String ROLE_STAGING = "staging";
    private static final String ROLE_TESTING = "testing";

    // --- Action/Operation Constants ---
    private static final String OP_GET_ALL = "getAllVacancies";
    private static final String OP_GET_LIVE = "getLiveVacancies";
    private static final String OP_GET_STAGING_NOT_PROD = "getVacanciesDeployedInStagingNotProd";
    private static final String OP_GET_BY_USERNAME = "getVacanciesByUsername";
    private static final String OP_GET_BY_SECTION = "getVacanciesBySection";
    private static final String OP_GET_BY_USER_AND_SEC = "getVacanciesByUsernameAndSection";
    private static final String OP_GET_ALL_CLOSED = "getAllClosedVacancy";
    private static final String OP_GET_BY_AD_NO = "getAllVacancyByAdvertisement";
    private static final String OP_MARK_PROD = "markVacancyDeployedInProd";
    private static final String OP_MARK_STAGING = "markVacancyDeployedInStaging";
    private static final String OP_MARK_PROD_BY_NUM = "markVacancyDeployedInProdByVacancyNum";
    private static final String OP_MARK_STAGING_BY_NUM = "markVacancyDeployedInStagingByVacancyNum";
    private static final String OP_ADD_VACANCY = "addVacancy";
    private static final String OP_ADD_VACANCY_FULL = "addVacancyFull";
    private static final String OP_UPDATE_VACANCY = "updateVacancy";
    private static final String OP_UPDATE_BY_NUM = "updateVacancyByVacancyNumber";
    private static final String OP_UPDATE_BY_ID = "updateVacancyByVacancyId";
    private static final String VACANCY_ID_LABEL = "VacancyId";
    private static final String OP_COMPLETE_VACANCY = "completeVacancy";
    private static final String OP_LINK_VACANCY = "linkVacancy";
    private static final String OP_UNLINK_VACANCY = "unlinkVacancy";
    private static final String OP_DELETE_VACANCY = "deleteVacancy";

    // --- Field Constants ---
    private static final String FLD_TEST_USER_REQ = "testUserRequest";
    private static final String FLD_USERNAME = "username";
    private static final String FLD_SECTION = "section";
    private static final String FLD_AD_NO = "advertisementNo";
    private static final String FLD_AD_ID = "advertisementId";
    private static final String FLD_VACANCY_ID = "vacancyId";
    private static final String FLD_VACANCY_NUM = "vacancyNum";

    // --- Message & Error Constants ---
    private static final String ERR_MARK_DEPLOYED = "Vacancy not found. Cannot mark %s as true";
    private static final String ERR_DETAILS_FILLED = "New Vacancy cannot have detail filled as true. Cannot create";
    private static final String ERR_VACANCY_EXISTS = "Vacancy with VacancyNumber %s exists. Cannot create";
    private static final String ERR_FILE_NO_EXISTS = "Vacancy with FileNo %s exists. Cannot create";
    private static final String ERR_VACANCY_ID_EXISTS = "Vacancy with VacancyId %s exists. Cannot create";
    private static final String ERR_VACANCY_NULL = "Vacancy cannot be null";
    private static final String ERR_CREATE_FAIL = "Failed to create vacancy";
    private static final String ERR_CREATE_FULL_FAIL = "Failed to create full vacancy";
    private static final String ERR_VACANCY_NOT_FOUND_UPDATE = "Vacancy with VacancyId %s does not exist. Cannot update";
    private static final String ERR_VACANCY_MISMATCH = "Vacancy with Vacancy Number %s has VacancyId %s. Does not match current request";
    private static final String ERR_IDS_NULL = "Both VacancyID and VacancyNumber cannot be null. Cannot %s";
    private static final String ERR_NOT_FOUND_BOTH = "Vacancy not found for both VacancyID %s and VacancyNumber %s. Cannot %s";
    private static final String ERR_ALREADY_LINKED = "Vacancy with VacancyID %s and VacancyNumber %s. Already Linked To Ad ID %s and/or Ad Number %s";

    // --- Logging & formatting Constants ---
    private static final String LOG_GET_LIVE_CALLED = "getLiveVacancies called. x-user-role=%s, testUserRequest=%s";
    private static final String LOG_GET_LIVE_RET = "getLiveVacancies returning %d records";
    private static final String LOG_ROLE_HEADER = "Received x-user-role header value: %s";
    private static final String LOG_DETAILS_FILLED = "New Vacancy cannot have detail filled as true. Cannot create: %s";
    private static final String LOG_EXISTS = "Vacancy with %s %s already exists. Cannot create";
    private static final String LOG_ERR_CREATE = "Error in %s. error=%s";
    private static final String LOG_UPDATE_EXISTS = "Vacancy with VacancyNumber %s already exists. Returning existing vacancy";
    private static final String LOG_UPDATING = "Updating existing Vacancy Id : %s";
    private static final String LOG_IDS_NULL = "Both VacancyID and VacancyNumber cannot be null. Cannot %s";
    private static final String LOG_NOT_FOUND = "Vacancy not found for both VacancyID %s and VacancyNumber %s. Cannot %s";
    private static final String LOG_ALREADY_LINKED = "Vacancy with VacancyID %s and VacancyNumber %s. Already Linked To Ad ID %s and Ad Number %s";
    private static final String LOG_MUTATION_REQ = "%s %s request: %s";
    private static final String LOG_MUTATION_RES = "%s %s response: %s";
    private static final String LOG_JSON_FAIL = "Failed to serialize %s to JSON for logging";

    private static final String CORRELATION_PREFIX = "correlation";
    private static final String CORRELATION_VID = "|vacancyId=";
    private static final String CORRELATION_VNUM = "|vacancyNumber=";
    private static final String CORRELATION_UNKNOWN = "|unknown";
    private static final String STR_NULL = "null";
    private static final String STR_EMPTY = "";

    private static final String ACT_COMPLETE = "complete";
    private static final String ACT_LINK = "link to Ad";
    private static final String ACT_DELETE = "Delete";
    private static final String FLD_DEPLOYED_PROD = "deployedInProd";
    private static final String FLD_DEPLOYED_STAGING = "deployedInStaging";

    @Timed(value = "timerGetAllVacancies", description = "Latency of GetAllVacancies GraphQL endpoint")
    @Query("getAllVacancies")
    @Description("getAllVacancies")
    public List<Vacancy> getAllVacancies() {
        GraphQLLogHelper.logRequest(OP_GET_ALL, GraphQLLogHelper.fields());
        List<Vacancy> response = vacancyService.getAllVacancies();
        GraphQLLogHelper.logResponse(OP_GET_ALL, response);
        return response;
    }

    @Timed(value = "timerGetLiveVacancies", description = "Latency of GetLiveVacancies GraphQL endpoint")
    @Query("getLiveVacancies")
    @Description("getLiveVacancies")
    public List<Vacancy> getLiveVacancies() {
        String userRoleHeader = routingContext != null && routingContext.request() != null
                ? routingContext.request().getHeader(HEADER_USER_ROLE)
                : null;
        boolean testUserRequest = isTestUserRequest(userRoleHeader);

        Log.infof(LOG_GET_LIVE_CALLED, userRoleHeader, testUserRequest);

        GraphQLLogHelper.logRequest(OP_GET_LIVE, GraphQLLogHelper.fields(FLD_TEST_USER_REQ, testUserRequest));
        List<Vacancy> vacancies = vacancyService.getLiveVacancies(userRoleHeader);
        Log.infof(LOG_GET_LIVE_RET, vacancies == null ? 0 : vacancies.size());
        GraphQLLogHelper.logResponse(OP_GET_LIVE, vacancies);
        return vacancies;
    }

    private boolean isTestUserRequest(String userRoleHeader) {
        if (userRoleHeader == null) {
            return false;
        }
        Log.infof(LOG_ROLE_HEADER, userRoleHeader);
        return userRoleHeader.equalsIgnoreCase(ROLE_STAGING) || userRoleHeader.equalsIgnoreCase(ROLE_TESTING);
    }

    @Timed(value = "timerGetVacanciesDeployedInStagingNotProd", description = "Latency of getVacanciesDeployedInStagingNotProd GraphQL endpoint")
    @Query("getVacanciesDeployedInStagingNotProd")
    @Description("getVacanciesDeployedInStagingNotProd")
    public List<Vacancy> getVacanciesDeployedInStagingNotProd() {
        GraphQLLogHelper.logRequest(OP_GET_STAGING_NOT_PROD, GraphQLLogHelper.fields());
        List<Vacancy> response = vacancyService.getVacanciesDeployedInStagingNotProd();
        GraphQLLogHelper.logResponse(OP_GET_STAGING_NOT_PROD, response);
        return response;
    }

    @Timed(value = "timerGetVacanciesByUsername", description = "Latency of getVacanciesByUsername GraphQL endpoint")
    @Query("getVacanciesByUsername")
    @Description("getVacanciesByUsername")
    public List<Vacancy> getVacanciesByUsername(@Name("username") String username) {
        GraphQLLogHelper.logRequest(OP_GET_BY_USERNAME, GraphQLLogHelper.fields(FLD_USERNAME, username));
        List<Vacancy> response = vacancyService.getVacanciesByUsername(username);
        GraphQLLogHelper.logResponse(OP_GET_BY_USERNAME, response);
        return response;
    }

    @Timed(value = "timerGetVacanciesBySection", description = "Latency of getVacanciesBySection GraphQL endpoint")
    @Query("getVacanciesBySection")
    @Description("getVacanciesBySection")
    public List<Vacancy> getVacanciesBySection(@Name("section") String section) {
        GraphQLLogHelper.logRequest(OP_GET_BY_SECTION, GraphQLLogHelper.fields(FLD_SECTION, section));
        List<Vacancy> response = vacancyService.getVacanciesBySection(section);
        GraphQLLogHelper.logResponse(OP_GET_BY_SECTION, response);
        return response;
    }

    @Timed(value = "timerGetVacanciesByUsernameAndSection", description = "Latency of getVacanciesByUsernameAndSection GraphQL endpoint")
    @Query("getVacanciesByUsernameAndSection")
    @Description("getVacanciesByUsernameAndSection")
    public List<Vacancy> getVacanciesByUsernameAndSection(
            @Name("username") String username,
            @Name("section") String section) {
        GraphQLLogHelper.logRequest(OP_GET_BY_USER_AND_SEC,
                GraphQLLogHelper.fields(FLD_USERNAME, username, FLD_SECTION, section));
        List<Vacancy> response = vacancyService.getVacanciesByUsernameAndSection(username, section);
        GraphQLLogHelper.logResponse(OP_GET_BY_USER_AND_SEC, response);
        return response;
    }

    @Timed(value = "timerGetAllClosedVacancy", description = "Latency of GetAllClosedVacancy GraphQL endpoint")
    @Query("getAllClosedVacancy")
    @Description("getAllClosedVacancy")
    public List<Vacancy> getAllClosedVacancy() {
        GraphQLLogHelper.logRequest(OP_GET_ALL_CLOSED, GraphQLLogHelper.fields());
        List<Vacancy> response = vacancyService.getAllClosedVacancy();
        GraphQLLogHelper.logResponse(OP_GET_ALL_CLOSED, response);
        return response;
    }

    @Timed(value = "timerGetAllVacancyByAdvertisement", description = "Latency of GetAllVacancyByAdvertisement GraphQL endpoint")
    @Query("getAllVacancyByAdvertisement")
    @Description("getAllVacancyByAdvertisement")
    public List<Vacancy> getAllVacancyByAdvertisement(@Name("advertisementNo") String advertisementNo) {
        GraphQLLogHelper.logRequest(OP_GET_BY_AD_NO, GraphQLLogHelper.fields(FLD_AD_NO, advertisementNo));
        List<Vacancy> response = vacancyService.getAllVacancyByAdvertisement(advertisementNo);
        GraphQLLogHelper.logResponse(OP_GET_BY_AD_NO, response);
        return response;
    }

    @Timed(value = "timerGetVacancy", description = "Latency of GetVacancy GraphQL endpoint")
    @Query("getVacancyById")
    @Description("getVacancyById")
    public Vacancy getVacancy(@Name("vacancyId") String vacancyId) {
        return vacancyService.getVacancyById(vacancyId);
    }

    @Timed(value = "timerMarkVacancyDeployedInProd", description = "Latency of MarkVacancyDeployedInProd GraphQL endpoint")
    @Mutation("markVacancyDeployedInProd")
    @Description("Set deployedInProd to true")
    public Vacancy markVacancyDeployedInProd(
            @Name("vacancyId") String vacancyId,
            @Name("vacancyNum") String vacancyNum) {
        GraphQLLogHelper.logRequest(OP_MARK_PROD,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum));
        Vacancy updatedVacancy = vacancyService.markVacancyDeployedInProd(vacancyId, vacancyNum);

        if (updatedVacancy == null) {
            throw new AppException(String.format(ERR_MARK_DEPLOYED, FLD_DEPLOYED_PROD));
        }

        GraphQLLogHelper.logResponse(OP_MARK_PROD, updatedVacancy);
        return updatedVacancy;
    }

    @Timed(value = "timerMarkVacancyDeployedInStaging", description = "Latency of MarkVacancyDeployedInStaging GraphQL endpoint")
    @Mutation("markVacancyDeployedInStaging")
    @Description("Set deployedInStaging to true")
    public Vacancy markVacancyDeployedInStaging(
            @Name("vacancyId") String vacancyId,
            @Name("vacancyNum") String vacancyNum) {
        GraphQLLogHelper.logRequest(OP_MARK_STAGING,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum));
        Vacancy updatedVacancy = vacancyService.markVacancyDeployedInStaging(vacancyId, vacancyNum);

        if (updatedVacancy == null) {
            throw new AppException(String.format(ERR_MARK_DEPLOYED, FLD_DEPLOYED_STAGING));
        }

        GraphQLLogHelper.logResponse(OP_MARK_STAGING, updatedVacancy);
        return updatedVacancy;
    }

    @Timed(value = "timerMarkVacancyDeployedInProdByVacancyNum", description = "Latency of MarkVacancyDeployedInProdByVacancyNum GraphQL endpoint")
    @Mutation("markVacancyDeployedInProdByVacancyNum")
    @Description("Set deployedInProd to true using vacancyNum only")
    public Vacancy markVacancyDeployedInProd(
            @Name("vacancyNum") String vacancyNum) {
        GraphQLLogHelper.logRequest(OP_MARK_PROD_BY_NUM, GraphQLLogHelper.fields(FLD_VACANCY_NUM, vacancyNum));
        Vacancy updatedVacancy = vacancyService.markVacancyDeployedInProd(null, vacancyNum);

        if (updatedVacancy == null) {
            throw new AppException(String.format(ERR_MARK_DEPLOYED, FLD_DEPLOYED_PROD));
        }

        GraphQLLogHelper.logResponse(OP_MARK_PROD_BY_NUM, updatedVacancy);
        return updatedVacancy;
    }

    @Timed(value = "timerMarkVacancyDeployedInStagingByVacancyNum", description = "Latency of MarkVacancyDeployedInStagingByVacancyNum GraphQL endpoint")
    @Mutation("markVacancyDeployedInStagingByVacancyNum")
    @Description("Set deployedInStaging to true using vacancyNum only")
    public Vacancy markVacancyDeployedInStaging(
            @Name("vacancyNum") String vacancyNum) {
        GraphQLLogHelper.logRequest(OP_MARK_STAGING_BY_NUM, GraphQLLogHelper.fields(FLD_VACANCY_NUM, vacancyNum));
        Vacancy updatedVacancy = vacancyService.markVacancyDeployedInStaging(null, vacancyNum);

        if (updatedVacancy == null) {
            throw new AppException(String.format(ERR_MARK_DEPLOYED, FLD_DEPLOYED_STAGING));
        }

        GraphQLLogHelper.logResponse(OP_MARK_STAGING_BY_NUM, updatedVacancy);
        return updatedVacancy;
    }

    @Timed(value = "timerAddVacancy", description = "Latency of Add Vacancy mutation")
    @Mutation("addVacancy")
    @Description("Add a new vacancy")
    public Vacancy createVacancy(
            @Name("newVacancy") VacancyInput newVacancy) {

        try {
            logMutationRequest(OP_ADD_VACANCY, newVacancy);
            validateCreationForVacancy(newVacancy.getId(), newVacancy.getFileNo(),
                    newVacancy.getDetailsFilled());

            Vacancy vacancy = new Vacancy();
            vacancy.setVacancyId(newVacancy.getId());
            vacancy.setVacancyNumber(newVacancy.getVacancyNumber());
            vacancy.setAdvertisementId(newVacancy.getAdvertisementId());
            vacancy.setAdvertisementNo(newVacancy.getAdvertisementNo());
            vacancy.setCreatedBy(newVacancy.getCreatedBy());
            vacancy.setSection(newVacancy.getSection());
            vacancy.setDetailsFilled(Boolean.TRUE.equals(newVacancy.getDetailsFilled()));
            vacancy.setDeployedInStaging(Boolean.TRUE.equals(newVacancy.getDeployedInStaging()));
            vacancy.setDeployedInProd(Boolean.TRUE.equals(newVacancy.getDeployedInProd()));
            vacancy.setMinistry(newVacancy.getMinistry());
            vacancy.setDepartment(newVacancy.getDepartment());
            vacancy.setOrganization(newVacancy.getOrganization());
            vacancy.setPostName(newVacancy.getPostName());
            vacancy.setNoOfPosts(newVacancy.getNoOfPosts());
            vacancy.setFileNo(newVacancy.getFileNo());
            vacancy.setCreatedAt(vacancyService.nowIst());
            vacancy.setLastEditedAt(vacancyService.nowIst());
            vacancy.setOpeningDate(vacancyService.convertStringtoDateTime(newVacancy.getOpeningDate()));
            vacancy.setClosingDate(vacancyService.convertStringtoDateTime(newVacancy.getClosingDate()));
            vacancy.setAgeCalculationDate(vacancyService.convertStringtoDate(newVacancy.getAgeCalculationDate()));
            vacancy.setExperienceCalculationDate(
                    vacancyService.convertStringtoDate(newVacancy.getExperienceCalculationDate()));
            vacancy.setPrintingDate(vacancyService.convertStringtoDateTime(newVacancy.getPrintingDate()));
            vacancy.setFormData(new FormData());

            Vacancy response = vacancyService.createVacancy(vacancy);
            logMutationResponse(OP_ADD_VACANCY, response);
            return response;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            Log.errorf(e, LOG_ERR_CREATE, OP_ADD_VACANCY, e.getMessage());
            throw new AppException(ERR_CREATE_FAIL, e);
        }
    }

    @Timed(value = "timerAddVacancyFull", description = "Latency of Add Vacancy Full mutation")
    @Mutation("addVacancyFull")
    @Description("Add a full vacancy object")
    public Vacancy createVacancyFull(
            @Name("newVacancy") Vacancy newVacancy) {

        try {
            logMutationRequest(OP_ADD_VACANCY_FULL, newVacancy);

            if (newVacancy == null) {
                throw new AppException(ERR_VACANCY_NULL);
            }

            validateForCreation(newVacancy.getVacancyId(), newVacancy.getVacancyNumber(), newVacancy.getFileNo(), null);

            if (newVacancy.getCreatedAt() == null) {
                newVacancy.setCreatedAt(vacancyService.nowIst());
            }
            if (newVacancy.getLastEditedAt() == null) {
                newVacancy.setLastEditedAt(vacancyService.nowIst());
            }
            if (newVacancy.getFormData() == null) {
                newVacancy.setFormData(new FormData());
            }

            Vacancy response = vacancyService.createVacancy(newVacancy);
            logMutationResponse(OP_ADD_VACANCY_FULL, response);
            return response;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            Log.errorf(e, LOG_ERR_CREATE, OP_ADD_VACANCY_FULL, e.getMessage());
            throw new AppException(ERR_CREATE_FULL_FAIL, e);
        }
    }

    @Timed(value = "timerUpdateVacancy", description = "Latency of UpdateVacancy GraphQL endpoint")
    @Mutation("updateVacancy")
    @Description("Update vacancy")
    public Vacancy updateVacancy(
            @Name("newVacancy") VacancyInput newVacancy) {
        logMutationRequest(OP_UPDATE_VACANCY, newVacancy);
        Vacancy response = performVacancyUpdate(newVacancy);
        logMutationResponse(OP_UPDATE_VACANCY, response);
        return response;
    }

    @Timed(value = "timerUpdateVacancyByVacancyNumber", description = "Latency of UpdateVacancyByVacancyNumber GraphQL endpoint")
    @Mutation("updateVacancyByVacancyNumber")
    @Description("Update vacancy only when vacancy number does not already exist")
    public Vacancy updateVacancyByVacancyNumber(
            @Name("newVacancy") VacancyInput newVacancy) {

        logMutationRequest(OP_UPDATE_BY_NUM, newVacancy);

        if (vacancyService.vacancyExists(newVacancy.getVacancyNumber())) {
            Log.infof(LOG_UPDATE_EXISTS, newVacancy.getVacancyNumber());
            Vacancy response = vacancyService.getVacancyByNumber(newVacancy.getVacancyNumber());
            logMutationResponse(OP_UPDATE_BY_NUM, response);
            return response;
        }

        Vacancy response = performVacancyUpdate(newVacancy);
        logMutationResponse(OP_UPDATE_BY_NUM, response);
        return response;
    }

    @Timed(value = "timerUpdateVacancyByVacancyId", description = "Latency of UpdateVacancyByVacancyId GraphQL endpoint")
    @Mutation("updateVacancyByVacancyId")
    @Description("Update vacancy by vacancyId")
    public Vacancy updateVacancyByVacancyId(
            @Name("newVacancy") VacancyInput newVacancy) {
        logMutationRequest(OP_UPDATE_BY_ID, newVacancy);
        Vacancy response = performVacancyUpdate(newVacancy);
        logMutationResponse(OP_UPDATE_BY_ID, response);
        return response;
    }

    @Timed(value = "timerCompleteVacancy", description = "Latency of CompleteVacancy GraphQL endpoint")
    @Mutation("completeVacancy")
    @Description("Complete vacancy")
    public Vacancy completeVacancy(
            @Name("vacancyId") String vacancyId,
            @Name("vacancyNum") String vacancyNum) {

        GraphQLLogHelper.logRequest(OP_COMPLETE_VACANCY,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum));
        Vacancy vacancyToLock = resolveVacancyByIdOrNumber(vacancyId, vacancyNum, ACT_COMPLETE);

        if (!vacancyToLock.isDetailsFilled()) {
            vacancyToLock.setDetailsFilled(true);
            vacancyToLock = vacancyService.updateVacancy(vacancyToLock);
        }

        GraphQLLogHelper.logResponse(OP_COMPLETE_VACANCY, vacancyToLock);
        return vacancyToLock;
    }

    @Timed(value = "timerLinkVacancy", description = "Latency of LinkVacancy GraphQL endpoint")
    @Mutation("linkVacancy")
    @Description("Link Vacancy to Ad")
    public Vacancy linkVacancy(
            @Name("vacancyId") String vacancyId,
            @Name("vacancyNum") String vacancyNum,
            @NonNull @Name("advertisementId") String adId,
            @NonNull @Name("advertisementNo") String adNum) {

        GraphQLLogHelper.logRequest(OP_LINK_VACANCY,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum, FLD_AD_ID, adId,
                        FLD_AD_NO, adNum));

        Vacancy vacancyToLink = resolveVacancyByIdOrNumber(vacancyId, vacancyNum, ACT_LINK + " " + adId);

        if (!canVacancyBeLinkedToAdvertisement(vacancyToLink)) {
            Log.infof(LOG_ALREADY_LINKED, vacancyId, vacancyNum, adId, adNum);
            throw new AppException(String.format(ERR_ALREADY_LINKED, vacancyId, vacancyNum, adId, adNum));
        }

        vacancyToLink.setAdvertisementId(adId);
        vacancyToLink.setAdvertisementNo(adNum);

        Vacancy response = vacancyService.updateVacancy(vacancyToLink);
        GraphQLLogHelper.logResponse(OP_LINK_VACANCY, response);
        return response;
    }

    @Timed(value = "timerUnlinkVacancy", description = "Latency of UnlinkVacancy GraphQL endpoint")
    @Mutation("unlinkVacancy")
    @Description("Unlink Vacancy to Ad")
    public Vacancy unlinkVacancy(
            @Name("vacancyId") String vacancyId,
            @Name("vacancyNum") String vacancyNum,
            @NonNull @Name("advertisementId") String adId,
            @NonNull @Name("advertisementNo") String adNum) {

        GraphQLLogHelper.logRequest(OP_UNLINK_VACANCY,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum, FLD_AD_ID, adId,
                        FLD_AD_NO, adNum));

        Vacancy vacancyToLink = resolveVacancyByIdOrNumber(vacancyId, vacancyNum, ACT_LINK + " " + adId);

        vacancyToLink.setAdvertisementId(STR_EMPTY);
        vacancyToLink.setAdvertisementNo(STR_EMPTY);
        vacancyToLink.setVacancyNumber(STR_EMPTY);
        vacancyToLink.setOpeningDate(null);
        vacancyToLink.setClosingDate(null);
        vacancyToLink.setAgeCalculationDate(null);
        vacancyToLink.setExperienceCalculationDate(null);
        vacancyToLink.setPrintingDate(null);
        vacancyToLink.setDeployedInProd(false);
        vacancyToLink.setDeployedInStaging(false);

        Vacancy response = vacancyService.updateVacancy(vacancyToLink);
        GraphQLLogHelper.logResponse(OP_UNLINK_VACANCY, response);
        return response;
    }

    @Timed(value = "timerDeleteVacancy", description = "Latency of DeleteVacancy GraphQL endpoint")
    @Mutation("deleteVacancy")
    @Description("Delete Vacancy")
    public boolean deleteVacancy(
            @Name("vacancyId") String vacancyId,
            @Name("vacancyNum") String vacancyNum) {

        GraphQLLogHelper.logRequest(OP_DELETE_VACANCY,
                GraphQLLogHelper.fields(FLD_VACANCY_ID, vacancyId, FLD_VACANCY_NUM, vacancyNum));

        Vacancy vacancyToDel = resolveVacancyByIdOrNumber(vacancyId, vacancyNum, ACT_DELETE);
        vacancyService.deleteVacancy(vacancyToDel);

        boolean isDeleted = !vacancyService.vacancyExists(vacancyNum) && !vacancyService.vacancyIdExists(vacancyId);
        GraphQLLogHelper.logResponse(OP_DELETE_VACANCY, isDeleted);
        return isDeleted;
    }

    // =========================================================================
    // Private Helper Methods (Cognitive Complexity Reducers)
    // =========================================================================

    private void validateForCreation(String id, String vacancyNumber, String fileNo, Boolean detailsFilled) {
        if (Boolean.TRUE.equals(detailsFilled)) {
            Log.infof(LOG_DETAILS_FILLED, vacancyNumber);
            throw new AppException(ERR_DETAILS_FILLED);
        }
        if (vacancyNumber != null && vacancyService.vacancyExists(vacancyNumber)) {
            Log.infof(LOG_EXISTS, "VacancyNumber", vacancyNumber);
            throw new AppException(String.format(ERR_VACANCY_EXISTS, vacancyNumber));
        }
        if (fileNo != null && vacancyService.vacancyFileNoExists(fileNo)) {
            Log.infof(LOG_EXISTS, "FileNo", fileNo);
            throw new AppException(String.format(ERR_FILE_NO_EXISTS, fileNo));
        }
        if (id != null && vacancyService.vacancyIdExists(id)) {
            Log.infof(LOG_EXISTS, VACANCY_ID_LABEL, id);
            throw new AppException(String.format(ERR_VACANCY_ID_EXISTS, id));
        }
    }

    // =========================================================================
    // validationfor creationvacancy
    // =========================================================================

    private void validateCreationForVacancy(String id, String fileNo, Boolean detailsFilled) {
        if (Boolean.TRUE.equals(detailsFilled)) {
            Log.infof(LOG_DETAILS_FILLED, id);
            throw new AppException(ERR_DETAILS_FILLED);
        }
        if (fileNo != null && !fileNo.isBlank() && vacancyService.vacancyFileNoExists(fileNo)) {
            Log.infof(LOG_EXISTS, "FileNo", fileNo);
            throw new AppException(String.format(ERR_FILE_NO_EXISTS, fileNo));
        }
        if (id != null && !id.isBlank() && vacancyService.vacancyIdExists(id)) {
            Log.infof(LOG_EXISTS, VACANCY_ID_LABEL, id);
            throw new AppException(String.format(ERR_VACANCY_ID_EXISTS, id));
        }
    }

    private Vacancy resolveVacancyByIdOrNumber(String vacancyId, String vacancyNum, String actionContext) {
        if (vacancyId == null && vacancyNum == null) {
            Log.infof(LOG_IDS_NULL, actionContext);
            throw new AppException(String.format(ERR_IDS_NULL, actionContext));
        }

        Vacancy vacancy = vacancyId != null ? vacancyService.getVacancyById(vacancyId) : null;
        if (vacancy == null && vacancyNum != null) {
            vacancy = vacancyService.getVacancyByNumber(vacancyNum);
        }

        if (vacancy == null) {
            Log.infof(LOG_NOT_FOUND, vacancyId, vacancyNum, actionContext);
            throw new AppException(String.format(ERR_NOT_FOUND_BOTH, vacancyId, vacancyNum, actionContext));
        }
        return vacancy;
    }

    private Vacancy performVacancyUpdate(VacancyInput newVacancy) {
        if (!vacancyService.vacancyIdExists(newVacancy.getId())) {
            Log.infof(LOG_EXISTS, VACANCY_ID_LABEL, newVacancy.getId());
            throw new AppException(String.format(ERR_VACANCY_NOT_FOUND_UPDATE, newVacancy.getId()));
        }

        Log.infof(LOG_UPDATING, newVacancy.getId());
        Vacancy vacancy = vacancyService.getVacancyById(newVacancy.getId());

        if (!vacancy.getVacancyId().equals(newVacancy.getId())) {
            Log.infof(ERR_VACANCY_MISMATCH, vacancy.getVacancyNumber(), vacancy.getVacancyId());
            throw new AppException(String.format(ERR_VACANCY_NOT_FOUND_UPDATE, newVacancy.getVacancyNumber()));
        }

        applyUpdatesToVacancy(vacancy, newVacancy);
        return vacancyService.updateVacancy(vacancy);
    }

    private void applyUpdatesToVacancy(Vacancy vacancy, VacancyInput newVacancy) {

        if (newVacancy.getAdvertisementId() != null)
            vacancy.setAdvertisementId(newVacancy.getAdvertisementId());
        if (newVacancy.getAdvertisementNo() != null)
            vacancy.setAdvertisementNo(newVacancy.getAdvertisementNo());
        if (newVacancy.getDeployedInStaging() != null)
            vacancy.setDeployedInStaging(newVacancy.getDeployedInStaging());
        if (newVacancy.getDeployedInProd() != null)
            vacancy.setDeployedInProd(newVacancy.getDeployedInProd());
        if (newVacancy.getMinistry() != null)
            vacancy.setMinistry(newVacancy.getMinistry());
        if (newVacancy.getDepartment() != null)
            vacancy.setDepartment(newVacancy.getDepartment());
        if (newVacancy.getOrganization() != null)
            vacancy.setOrganization(newVacancy.getOrganization());
        if (newVacancy.getPostName() != null)
            vacancy.setPostName(newVacancy.getPostName());
        if (newVacancy.getNoOfPosts() != null)
            vacancy.setNoOfPosts(newVacancy.getNoOfPosts());
        if (newVacancy.getFileNo() != null)
            vacancy.setFileNo(newVacancy.getFileNo());

        if (newVacancy.getVacancyNumber() != null && !vacancyService.vacancyExists(newVacancy.getVacancyNumber())) {
            vacancy.setVacancyNumber(newVacancy.getVacancyNumber());
        }

        vacancy.setLastEditedAt(vacancyService.nowIst());
        setVacancyDateFields(vacancy, newVacancy);

    }

    private void setVacancyDateFields(Vacancy vacancy, VacancyInput newVacancy) {

        if (newVacancy.getOpeningDate() != null) {
            vacancy.setOpeningDate(vacancyService.convertStringtoDateTime(newVacancy.getOpeningDate()));
        }
        if (newVacancy.getClosingDate() != null) {
            vacancy.setClosingDate(vacancyService.convertStringtoDateTime(newVacancy.getClosingDate()));
        }
        if (newVacancy.getAgeCalculationDate() != null) {
            vacancy.setAgeCalculationDate(vacancyService.convertStringtoDate(newVacancy.getAgeCalculationDate()));
        }
        if (newVacancy.getExperienceCalculationDate() != null) {
            vacancy.setExperienceCalculationDate(
                    vacancyService.convertStringtoDate(newVacancy.getExperienceCalculationDate()));
        }
        if (newVacancy.getPrintingDate() != null) {
            vacancy.setPrintingDate(vacancyService.convertStringtoDateTime(newVacancy.getPrintingDate()));
        }
    }

    private boolean canVacancyBeLinkedToAdvertisement(Vacancy vacancy) {
        boolean noAdId = vacancy.getAdvertisementId() == null || vacancy.getAdvertisementId().isBlank();
        boolean noAdNum = vacancy.getAdvertisementNo() == null || vacancy.getAdvertisementNo().isBlank();
        return noAdId && noAdNum;
    }

    private void logMutationRequest(String mutationName, Object request) {
        Log.infof(LOG_MUTATION_REQ, buildVacancyCorrelation(request), mutationName, toJson(request));
    }

    private void logMutationResponse(String mutationName, Object response) {
        Log.infof(LOG_MUTATION_RES, buildVacancyCorrelation(response), mutationName, toJson(response));
    }

    private String buildVacancyCorrelation(Object value) {
        String vacancyId = null;
        String vacancyNumber = null;

        if (value instanceof VacancyInput vacancyInput) {
            vacancyId = vacancyInput.getId();
            vacancyNumber = vacancyInput.getVacancyNumber();
        } else if (value instanceof Vacancy vacancy) {
            vacancyId = vacancy.getVacancyId();
            vacancyNumber = vacancy.getVacancyNumber();
        }

        StringBuilder correlation = new StringBuilder(CORRELATION_PREFIX);

        if (hasText(vacancyId))
            correlation.append(CORRELATION_VID).append(vacancyId);
        if (hasText(vacancyNumber))
            correlation.append(CORRELATION_VNUM).append(vacancyNumber);
        if (!hasText(vacancyId) && !hasText(vacancyNumber))
            correlation.append(CORRELATION_UNKNOWN);

        return correlation.toString();
    }

    private String toJson(Object value) {
        if (value == null)
            return STR_NULL;
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            Log.warnf(e, LOG_JSON_FAIL, value.getClass().getSimpleName());
            return String.valueOf(value);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}