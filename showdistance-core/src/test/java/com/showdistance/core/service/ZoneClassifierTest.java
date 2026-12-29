package com.showdistance.core.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ZoneClassifier — классификатор зон")
class ZoneClassifierTest {

    @ParameterizedTest(name = "km={0} → Зона {1} / {2}")
    @CsvSource({
            "0,    'Зона 0', 'З0_km'",
            "1,    'Зона 1', '0_50_km'",
            "50,   'Зона 1', '0_50_km'",
            "51,   'Зона 2', '51_100_km'",
            "100,  'Зона 2', '51_100_km'",
            "101,  'Зона 3', '101_600_km'",
            "600,  'Зона 3', '101_600_km'",
            "601,  'Зона 4', '601_1200_km'",
            "1200, 'Зона 4', '601_1200_km'",
            "1201, 'Зона 5', '1201_3000_km'",
            "3000, 'Зона 5', '1201_3000_km'",
            "3001, 'Зона 6', '3001_5000_km'",
            "5000, 'Зона 6', '3001_5000_km'",
            "5001, 'Зона 7', '5001_7000_km'",
            "7000, 'Зона 7', '5001_7000_km'"
    })
    void boundaryValues(double km, String expectedCode, String expectedKm) {
        assertEquals(expectedCode, ZoneClassifier.zoneCode(km));
        assertEquals(expectedKm, ZoneClassifier.zoneKm(km));
    }

    @ParameterizedTest(name = "km={0} вне диапазона")
    @ValueSource(doubles = {7001.0, 10000.0, -1.0})
    void outOfRangeThrows(double km) {
        assertThrows(IllegalArgumentException.class, () -> ZoneClassifier.zoneCode(km));
        assertThrows(IllegalArgumentException.class, () -> ZoneClassifier.zoneKm(km));
    }

    @Test
    @DisplayName("Дробные значения входят в правильную зону")
    void fractionalValues() {
        assertEquals("Зона 1", ZoneClassifier.zoneCode(0.5));
        assertEquals("Зона 2", ZoneClassifier.zoneCode(50.5));
        assertEquals("Зона 3", ZoneClassifier.zoneCode(100.5));
        assertEquals("Зона 4", ZoneClassifier.zoneCode(600.5));
    }

    @Test
    @DisplayName("NaN → IllegalArgumentException")
    void nanThrows() {
        assertThrows(IllegalArgumentException.class, () -> ZoneClassifier.zoneCode(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> ZoneClassifier.zoneKm(Double.NaN));
    }
}
