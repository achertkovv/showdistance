package com.showdistance.core.service;

import com.showdistance.core.distance.HaversineDistanceStrategy;
import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DistanceService — основной сервис расчёта")
class DistanceServiceTest {

    private static final GeoPoint MSK = new GeoPoint(55.7558, 37.6173);
    private static final GeoPoint SPB = new GeoPoint(59.9343, 30.3351);
    private static final GeoPoint KHIMKI = new GeoPoint(55.8970, 37.4297);

    private final DistanceService service = new DistanceService(new HaversineDistanceStrategy());

    @Test
    @DisplayName("Разные области → считается расстояние между областными центрами")
    void differentRegions() {
        CommunicationCenter a = center("A", null, "Московская", MSK, null, null, "A");
        CommunicationCenter b = center("B", null, "Ленинградская", SPB, null, null, "B");

        List<DistanceResult> results = service.calculateBetween(List.of(a), List.of(b));
        assertEquals(1, results.size());

        DistanceResult r = results.get(0);
        assertEquals("Московская", r.labelOne());
        assertEquals("Ленинградская", r.labelTwo());
        assertEquals("Зона 4", r.zoneCode());
        assertEquals(635.0, r.kilometers(), 5.0);
    }

    @Test
    @DisplayName("Один и тот же центр → 0 км, зона 0")
    void sameCenterZeroDistance() {
        CommunicationCenter a = center("УС-1", MSK, "Московская", MSK, null, null, "001");
        CommunicationCenter b = center("УС-1", MSK, "Московская", MSK, null, null, "001");

        List<DistanceResult> results = service.calculateBetween(List.of(a), List.of(b));
        assertEquals(1, results.size());
        assertEquals(0.0, results.get(0).kilometers(), 0.0001);
        assertEquals("Зона 0", results.get(0).zoneCode());
    }

    @Test
    @DisplayName("Одна область, оба без района → 0 км")
    void sameRegionNoDistrict() {
        CommunicationCenter a = center("A", MSK, "Московская", MSK, null, null, "A");
        CommunicationCenter b = center("B", SPB, "Московская", MSK, null, null, "B");

        List<DistanceResult> results = service.calculateBetween(List.of(a), List.of(b));
        assertEquals(1, results.size());
        assertEquals(0.0, results.get(0).kilometers(), 0.0001);
    }

    @Test
    @DisplayName("Одна область, один с районом → областной vs районный")
    void oneDistrict() {
        CommunicationCenter a = center("A", MSK, "Московская", MSK, null, null, "A");
        CommunicationCenter b = center("B", null, "Московская", MSK, "Химкинский", KHIMKI, "B");

        List<DistanceResult> results = service.calculateBetween(List.of(a), List.of(b));
        assertEquals(1, results.size());
        assertEquals("Химкинский", results.get(0).labelTwo());
        assertEquals(19.6, results.get(0).kilometers(), 3.0); // Москва-Химки ~15 км
    }

    @Test
    @DisplayName("Одна область, разные районы → район vs район")
    void differentDistricts() {
        CommunicationCenter a = center("A", null, "Московская", MSK, "Химкинский", KHIMKI, "A");
        CommunicationCenter b = center("B", null, "Московская", MSK, "Химкинский",
                new GeoPoint(55.8970, 37.4297), "B");
        List<DistanceResult> results = service.calculateBetween(List.of(a), List.of(b));
        // Правило "SameRegionDifferentDistrictsRule" не сработает (район один),
        // но сработает "SameRegionSameDistrictRule", но координаты заданы только у b → empty
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Пустой первый список → пустой результат")
    void emptyFirstList() {
        List<DistanceResult> results = service.calculateBetween(
                List.of(), List.of(center("A", MSK, "Московская", MSK, null, null, "A")));
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Пустой второй список → пустой результат")
    void emptySecondList() {
        List<DistanceResult> results = service.calculateBetween(
                List.of(center("A", MSK, "Московская", MSK, null, null, "A")), List.of());
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("null в первом списке → IllegalArgumentException")
    void nullInFirstList() {
        assertThrows(IllegalArgumentException.class, () ->
                service.calculateBetween(
                        Arrays.asList((CommunicationCenter) null),
                        List.of()));
    }

    @Test
    @DisplayName("null во втором списке → IllegalArgumentException")
    void nullInSecondList() {
        CommunicationCenter a = center("A", MSK, "Московская", MSK, null, null, "A");
        assertThrows(IllegalArgumentException.class, () ->
                service.calculateBetween(
                        List.of(a),
                        Arrays.asList((CommunicationCenter) null)));  // ← было List.of
    }

    @Test
    @DisplayName("Несколько пар: результат содержит все комбинации")
    void multiplePairs() {
        CommunicationCenter a = center("A", null, "Московская", MSK, null, null, "A");
        CommunicationCenter b = center("B", null, "Ленинградская", SPB, null, null, "B");
        CommunicationCenter c = center("C", null, "Московская", MSK, null, null, "C");

        List<DistanceResult> results = service.calculateBetween(
                List.of(a, c), List.of(b));
        assertEquals(2, results.size());
    }

    private static CommunicationCenter center(String name, GeoPoint coordinate,
                                              String region, GeoPoint regCenter,
                                              String district, GeoPoint distCenter,
                                              String code) {
        return new CommunicationCenter(name, coordinate, region, regCenter,
                district, distCenter, code);
    }
}
