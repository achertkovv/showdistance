package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Правила классификации")
class ClassificationRulesTest {

    private static final GeoPoint MSK = new GeoPoint(55.7558, 37.6173);
    private static final GeoPoint SPB = new GeoPoint(59.9343, 30.3351);
    private static final GeoPoint KHIMKI = new GeoPoint(55.8970, 37.4297);
    private static final GeoPoint ODINTSOVO = new GeoPoint(55.6789, 37.2639);

    // ---- SameCenterRule ----

    @Nested
    @DisplayName("SameCenterRule")
    class SameCenterRuleTest {

        private final SameCenterRule rule = new SameCenterRule();

        @Test
        @DisplayName("Одинаковые центры → zero")
        void sameCenterReturnsZero() {
            CommunicationCenter a = center("УС-1", MSK, "Московская", MSK, null, null, "001");
            CommunicationCenter b = center("УС-1", MSK, "Московская", MSK, null, null, "001");
            Optional<ClassificationResult> r = rule.classify(a, b);
            assertTrue(r.isPresent());
            assertTrue(r.get().zero());
        }

        @Test
        @DisplayName("Разные центры → empty")
        void differentCentersReturnEmpty() {
            CommunicationCenter a = center("УС-1", MSK, "Московская", MSK, null, null, "001");
            CommunicationCenter b = center("УС-2", SPB, "Ленинградская", SPB, null, null, "002");
            assertTrue(rule.classify(a, b).isEmpty());
        }
    }

    // ---- DifferentRegionsRule ----

    @Nested
    @DisplayName("DifferentRegionsRule")
    class DifferentRegionsRuleTest {

        private final DifferentRegionsRule rule = new DifferentRegionsRule();

        @Test
        @DisplayName("Разные области → расстояние между областными центрами")
        void differentRegions() {
            CommunicationCenter a = center("A", null, "Московская", MSK, null, null, "A");
            CommunicationCenter b = center("B", null, "Ленинградская", SPB, null, null, "B");
            Optional<ClassificationResult> r = rule.classify(a, b);
            assertTrue(r.isPresent());
            assertFalse(r.get().zero());
            assertEquals("Московская", r.get().labelOne());
            assertEquals("Ленинградская", r.get().labelTwo());
            assertEquals(MSK, r.get().pointOne());
            assertEquals(SPB, r.get().pointTwo());
        }

        @Test
        @DisplayName("Одна область → empty")
        void sameRegionReturnsEmpty() {
            CommunicationCenter a = center("A", null, "Московская", MSK, null, null, "A");
            CommunicationCenter b = center("B", null, "Московская", MSK, null, null, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }

        @Test
        @DisplayName("Регистр не важен")
        void caseInsensitive() {
            CommunicationCenter a = center("A", null, "московская", MSK, null, null, "A");
            CommunicationCenter b = center("B", null, "МОСКОВСКАЯ", MSK, null, null, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }
    }

    // ---- SameRegionBothNoDistrictRule ----

    @Nested
    @DisplayName("SameRegionBothNoDistrictRule")
    class SameRegionBothNoDistrictRuleTest {

        private final SameRegionBothNoDistrictRule rule = new SameRegionBothNoDistrictRule();

        @Test
        @DisplayName("Одна область, оба без района → zero")
        void bothNoDistrictReturnsZero() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, null, null, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, null, null, "B");
            Optional<ClassificationResult> r = rule.classify(a, b);
            assertTrue(r.isPresent());
            assertTrue(r.get().zero());
        }

        @Test
        @DisplayName("Разные области → empty")
        void differentRegionsReturnEmpty() {
            CommunicationCenter a = center("A", null, "Московская", MSK, null, null, "A");
            CommunicationCenter b = center("B", null, "Ленинградская", SPB, null, null, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }

        @Test
        @DisplayName("Один с районом → empty")
        void oneHasDistrictReturnsEmpty() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", MSK, "Московская", MSK, null, null, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }
    }

    // ---- SameRegionOneDistrictRule ----

    @Nested
    @DisplayName("SameRegionOneDistrictRule")
    class SameRegionOneDistrictRuleTest {

        private final SameRegionOneDistrictRule rule = new SameRegionOneDistrictRule();

        @Test
        @DisplayName("У first нет района, у second есть → областной vs районный")
        void firstNoDistrictSecondHas() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, null, null, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, "Химкинский", KHIMKI, "B");
            Optional<ClassificationResult> r = rule.classify(a, b);
            assertTrue(r.isPresent());
            assertEquals("Московская", r.get().labelOne());
            assertEquals("Химкинский", r.get().labelTwo());
            assertEquals(MSK, r.get().pointOne());
            assertEquals(KHIMKI, r.get().pointTwo());
        }

        @Test
        @DisplayName("У first есть район, у second нет → районный vs областной")
        void firstHasDistrictSecondNo() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, null, null, "B");
            Optional<ClassificationResult> r = rule.classify(a, b);
            assertTrue(r.isPresent());
            assertEquals("Химкинский", r.get().labelOne());
            assertEquals("Московская", r.get().labelTwo());
            assertEquals(KHIMKI, r.get().pointOne());
            assertEquals(MSK, r.get().pointTwo());
        }

        @Test
        @DisplayName("Оба с районом → empty")
        void bothHaveDistrict() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, "Одинцовский", ODINTSOVO, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }

        @Test
        @DisplayName("Оба без района → empty")
        void bothNoDistrict() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, null, null, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, null, null, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }
    }

    // ---- SameRegionDifferentDistrictsRule ----

    @Nested
    @DisplayName("SameRegionDifferentDistrictsRule")
    class SameRegionDifferentDistrictsRuleTest {

        private final SameRegionDifferentDistrictsRule rule = new SameRegionDifferentDistrictsRule();

        @Test
        @DisplayName("Одна область, разные районы → район vs район")
        void differentDistricts() {
            CommunicationCenter a = center("A", null, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", null, "Московская", MSK, "Одинцовский", ODINTSOVO, "B");
            Optional<ClassificationResult> r = rule.classify(a, b);
            assertTrue(r.isPresent());
            assertEquals("Химкинский", r.get().labelOne());
            assertEquals("Одинцовский", r.get().labelTwo());
            assertEquals(KHIMKI, r.get().pointOne());
            assertEquals(ODINTSOVO, r.get().pointTwo());
        }

        @Test
        @DisplayName("Один район → empty")
        void sameDistrict() {
            CommunicationCenter a = center("A", null, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", null, "Московская", MSK, "Химкинский", KHIMKI, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }

        @Test
        @DisplayName("Один без района → empty")
        void oneNoDistrict() {
            CommunicationCenter a = center("A", null, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", null, "Московская", MSK, null, null, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }
    }

    // ---- SameRegionSameDistrictRule ----

    @Nested
    @DisplayName("SameRegionSameDistrictRule")
    class SameRegionSameDistrictRuleTest {

        private final SameRegionSameDistrictRule rule = new SameRegionSameDistrictRule();

        @Test
        @DisplayName("Один район, координаты заданы → координаты УС")
        void sameDistrictWithCoords() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, "Химкинский", KHIMKI, "B");
            Optional<ClassificationResult> r = rule.classify(a, b);
            assertTrue(r.isPresent());
            assertEquals("A", r.get().labelOne());
            assertEquals("B", r.get().labelTwo());
            assertEquals(MSK, r.get().pointOne());
            assertEquals(SPB, r.get().pointTwo());
        }

        @Test
        @DisplayName("Один район, координаты null → empty")
        void sameDistrictNullCoords() {
            CommunicationCenter a = center("A", null, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, "Химкинский", KHIMKI, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }

        @Test
        @DisplayName("Разные районы → empty")
        void differentDistricts() {
            CommunicationCenter a = center("A", MSK, "Московская", MSK, "Химкинский", KHIMKI, "A");
            CommunicationCenter b = center("B", SPB, "Московская", MSK, "Одинцовский", ODINTSOVO, "B");
            assertTrue(rule.classify(a, b).isEmpty());
        }
    }

    private static CommunicationCenter center(String name, GeoPoint coordinate,
                                              String region, GeoPoint regCenter,
                                              String district, GeoPoint distCenter,
                                              String code) {
        return new CommunicationCenter(name, coordinate, region, regCenter,
                district, distCenter, code);
    }
}
