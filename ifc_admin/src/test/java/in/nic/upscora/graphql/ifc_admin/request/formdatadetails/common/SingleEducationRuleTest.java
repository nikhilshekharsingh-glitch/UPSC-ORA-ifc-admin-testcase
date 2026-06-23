package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.common;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SingleEducationRuleTest {

    @Test
    void constructor_createsObject_successfully() {
        SingleEducationRule rule = new SingleEducationRule();
        assertNotNull(rule);
    }

    @Test
    void setAndGet_basicStringFields_correctly() {
        SingleEducationRule rule = new SingleEducationRule();
        rule.setRuleId("RULE-001");
        rule.setType("ESSENTIAL");
        rule.setRequirementType("MANDATORY");
        rule.setPassOutYear("2020");
        rule.setDivision("FIRST");
        rule.setDocumentRequirementType("ORIGINAL");
        rule.setNatureInputMode("MANUAL");

        assertEquals("RULE-001", rule.getRuleId());
        assertEquals("ESSENTIAL", rule.getType());
        assertEquals("MANDATORY", rule.getRequirementType());
        assertEquals("2020", rule.getPassOutYear());
        assertEquals("FIRST", rule.getDivision());
        assertEquals("ORIGINAL", rule.getDocumentRequirementType());
        assertEquals("MANUAL", rule.getNatureInputMode());
    }

    @Test
    void setAndGet_integerFields_correctly() {
        SingleEducationRule rule = new SingleEducationRule();
        rule.setValidityMonths(6);
        rule.setValidityYears(2);
        rule.setDurationYears(4);
        rule.setDurationMonths(0);
        rule.setDurationDays(0);
        rule.setMinCount(1);

        assertEquals(6, rule.getValidityMonths());
        assertEquals(2, rule.getValidityYears());
        assertEquals(4, rule.getDurationYears());
        assertEquals(0, rule.getDurationMonths());
        assertEquals(0, rule.getDurationDays());
        assertEquals(1, rule.getMinCount());
    }

    @Test
    void setAndGet_listFields_correctly() {
        SingleEducationRule rule = new SingleEducationRule();
        List<String> degrees = Arrays.asList("B.Tech", "B.E.");
        List<String> subjects = Arrays.asList("Computer Science", "IT");

        rule.setDegreeLevel(Arrays.asList("GRADUATE"));
        rule.setDegreeName(degrees);
        rule.setSubject(subjects);
        rule.setNotes(Arrays.asList("Note 1"));
        rule.setUniversities(Arrays.asList("Delhi University"));
        rule.setRegisteredWith(Arrays.asList("Bar Council"));
        rule.setCertificateName(Arrays.asList("ISO Cert"));
        rule.setIssuingAuthority(Arrays.asList("UPSC"));
        rule.setInstituteName(Arrays.asList("IIT Delhi"));
        rule.setDiplomaName(Arrays.asList("Diploma in CS"));
        rule.setEmploymentTypes(Arrays.asList("FULL_TIME"));
        rule.setOrganizationTypes(Arrays.asList("GOVERNMENT"));
        rule.setNatureOptions(Arrays.asList("OPTION_A"));
        rule.setKindOfAuthorship(Arrays.asList("SOLE"));

        assertEquals(degrees, rule.getDegreeName());
        assertEquals(subjects, rule.getSubject());
        assertEquals("Delhi University", rule.getUniversities().get(0));
    }

    @Test
    void requiresDocument_defaultIsFalse() {
        SingleEducationRule rule = new SingleEducationRule();
        assertFalse(rule.isRequiresDocument());
    }

    @Test
    void requiresDocument_canBeSetTrue() {
        SingleEducationRule rule = new SingleEducationRule();
        rule.setRequiresDocument(true);
        assertTrue(rule.isRequiresDocument());
    }

    @Test
    void defaultValues_areNullForObjects() {
        SingleEducationRule rule = new SingleEducationRule();
        assertNull(rule.getRuleId());
        assertNull(rule.getType());
        assertNull(rule.getDegreeName());
        assertNull(rule.getValidityMonths());
        assertNull(rule.getMinCount());
    }

    @Test
    void setEmptyLists_doesNotThrow() {
        SingleEducationRule rule = new SingleEducationRule();
        assertDoesNotThrow(() -> rule.setSubjectSpecializations(Arrays.asList()));
        assertDoesNotThrow(() -> rule.setResultDetails(Arrays.asList()));
        assertDoesNotThrow(() -> rule.setExperienceDetails(Arrays.asList()));
    }
}
