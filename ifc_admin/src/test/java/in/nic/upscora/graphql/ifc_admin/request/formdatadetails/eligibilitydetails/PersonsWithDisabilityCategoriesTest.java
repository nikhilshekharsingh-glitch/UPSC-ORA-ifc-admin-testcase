package in.nic.upscora.graphql.ifc_admin.request.formdatadetails.eligibilitydetails;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.List;

class PersonsWithDisabilityCategoriesTest {

    @Test
    void testVisualDisability() {
        PersonsWithDisabilityCategories p = new PersonsWithDisabilityCategories();
        p.setVisualDisability(List.of("Blind"));
        assertEquals(List.of("Blind"), p.getVisualDisability());
    }

    @Test
    void testHearingDisability() {
        PersonsWithDisabilityCategories p = new PersonsWithDisabilityCategories();
        p.setHearingDisability(List.of("Deaf"));
        assertEquals(List.of("Deaf"), p.getHearingDisability());
    }

    @Test
    void testLocomotorDisability() {
        PersonsWithDisabilityCategories p = new PersonsWithDisabilityCategories();
        p.setLocomotorDisability(List.of("Wheelchair"));
        assertEquals(List.of("Wheelchair"), p.getLocomotorDisability());
    }

    @Test
    void testNeurodevelopmentalIntellectualDisabilities() {
        PersonsWithDisabilityCategories p = new PersonsWithDisabilityCategories();
        p.setNeurodevelopmentalIntellectualDisabilities(List.of("Autism"));
        assertEquals(List.of("Autism"), p.getNeurodevelopmentalIntellectualDisabilities());
    }

    @Test
    void testMultipleDisabilities() {
        PersonsWithDisabilityCategories p = new PersonsWithDisabilityCategories();
        p.setMultipleDisabilities(List.of("Multiple"));
        assertEquals(List.of("Multiple"), p.getMultipleDisabilities());
    }

    @Test
    void testAllFieldsNull() {
        PersonsWithDisabilityCategories p = new PersonsWithDisabilityCategories();
        assertNull(p.getVisualDisability());
        assertNull(p.getHearingDisability());
        assertNull(p.getLocomotorDisability());
        assertNull(p.getNeurodevelopmentalIntellectualDisabilities());
        assertNull(p.getMultipleDisabilities());
    }

    @Test
    void testSetAllFields() {
        PersonsWithDisabilityCategories p = new PersonsWithDisabilityCategories();
        p.setVisualDisability(List.of("A"));
        p.setHearingDisability(List.of("B"));
        p.setLocomotorDisability(List.of("C"));
        p.setNeurodevelopmentalIntellectualDisabilities(List.of("D"));
        p.setMultipleDisabilities(List.of("E"));
        assertNotNull(p.getVisualDisability());
        assertNotNull(p.getHearingDisability());
        assertNotNull(p.getLocomotorDisability());
        assertNotNull(p.getNeurodevelopmentalIntellectualDisabilities());
        assertNotNull(p.getMultipleDisabilities());
    }
}