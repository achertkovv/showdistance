package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ClassificationResolver — цепочка правил")
class ClassificationResolverTest {

    private final ClassificationResolver resolver = ClassificationResolver.createDefault();

    private static final GeoPoint MSK = new GeoPoint(55.7558, 37.6173);
    private static final GeoPoint SPB = new GeoPoint(59.9343, 30.3351);

    @Test
    @DisplayName("Правила идут в нужном порядке: SameCenterRule первое")
    void orderStartsSameCenter() {
        CommunicationCenter a = center("УС-1", MSK, "Московская", MSK, null, null, "001");
        CommunicationCenter b = center("УС-1", MSK, "Московская", MSK, null, null, "001");
        Optional<ClassificationResult> r = resolver.resolve(a, b);
        assertTrue(r.isPresent());
        assertTrue(r.get().zero());
    }

    @Test
    @DisplayName("Разные области → DifferentRegionsRule")
    void differentRegionsHandled() {
        CommunicationCenter a = center("A", null, "Московская", MSK, null, null, "A");
        CommunicationCenter b = center("B", null, "Ленинградская", SPB, null, null, "B");
        Optional<ClassificationResult> r = resolver.resolve(a, b);
        assertTrue(r.isPresent());
        assertFalse(r.get().zero());
        assertEquals(MSK, r.get().pointOne());
        assertEquals(SPB, r.get().pointTwo());
    }

    @Test
    @DisplayName("Одна область, оба без района → zero")
    void sameRegionBothNoDistrict() {
        CommunicationCenter a = center("A", MSK, "Московская", MSK, null, null, "A");
        CommunicationCenter b = center("B", SPB, "Московская", MSK, null, null, "B");
        Optional<ClassificationResult> r = resolver.resolve(a, b);
        assertTrue(r.isPresent());
        assertTrue(r.get().zero());
    }

    @Test
    @DisplayName("Ни одно правило не подошло → empty")
    void noRuleMatches() {
        // Одна область, один район, но оба с null-координатами
        CommunicationCenter a = center("A", null, "Московская", MSK, "Химкинский",
                new GeoPoint(55.8970, 37.4297), "A");
        CommunicationCenter b = center("B", null, "Московская", MSK, "Химкинский",
                new GeoPoint(55.8970, 37.4297), "B");
        assertTrue(resolver.resolve(a, b).isEmpty());
    }

    @Test
    @DisplayName("createDefault() содержит 6 правил")
    void defaultHasSixRules() {
        assertEquals(6, resolver.rules().size());
    }

    private static CommunicationCenter center(String name, GeoPoint coordinate,
                                              String region, GeoPoint regCenter,
                                              String district, GeoPoint distCenter,
                                              String code) {
        return new CommunicationCenter(name, coordinate, region, regCenter,
                district, distCenter, code);
    }
}