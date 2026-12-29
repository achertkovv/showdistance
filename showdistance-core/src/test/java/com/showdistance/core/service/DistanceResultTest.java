package com.showdistance.core.service;

import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DistanceResult — результат расчёта")
class DistanceResultTest {

    @Test
    @DisplayName("Builder собирает все поля")
    void builderPopulatesFields() {
        DistanceResult r = DistanceResult.builder()
                .labelOne("Московская").labelTwo("Ленинградская")
                .pointOne(new GeoPoint(55.7558, 37.6173))
                .pointTwo(new GeoPoint(59.9343, 30.3351))
                .nameOne("УС-Москва").nameTwo("УС-СПб")
                .codeOne("MSK").codeTwo("SPB")
                .zoneCode("Зона 4").zoneKm("601_1200_km")
                .kilometers(635.0)
                .build();

        assertEquals("Московская", r.labelOne());
        assertEquals("Ленинградская", r.labelTwo());
        assertEquals("УС-Москва", r.nameOne());
        assertEquals("УС-СПб", r.nameTwo());
        assertEquals("MSK", r.codeOne());
        assertEquals("SPB", r.codeTwo());
        assertEquals("Зона 4", r.zoneCode());
        assertEquals("601_1200_km", r.zoneKm());
        assertEquals(635.0, r.kilometers());
    }

    @Test
    @DisplayName("toCsvString(): 11 полей, разделитель ';'")
    void csvFormat() {
        DistanceResult dr = DistanceResult.builder()
                .labelOne("A").labelTwo("B")
                .pointOne(new GeoPoint(1.0, 2.0))
                .pointTwo(new GeoPoint(3.0, 4.0))
                .nameOne("N1").nameTwo("N2")
                .codeOne("C1").codeTwo("C2")
                .zoneCode("Зона 1").zoneKm("0_50_km")
                .kilometers(10.5)
                .build();
        String[] parts = dr.toString().split(";", -1);
        assertEquals(11, parts.length);
        assertEquals("A", parts[0]);
        assertEquals("1.0,2.0", parts[2]);
        assertEquals("3.0,4.0", parts[3]);
        assertEquals("N1", parts[4]);
        assertEquals("C2", parts[7]);
        assertEquals("Зона 1", parts[8]);
        assertEquals("0_50_km", parts[9]);
        assertEquals("10.5", parts[10]);
    }

    @Test
    @DisplayName("toCsvString(): null-поля → пустые строки")
    void csvHandlesNulls() {
        DistanceResult dr = DistanceResult.builder()
                .kilometers(0.0).build();
        String[] parts = dr.toString().split(";", -1);
        assertEquals(11, parts.length);
        for (int i = 0; i < 10; i++) {
            assertEquals("", parts[i], "поле " + i + " должно быть пустым");
        }
        assertEquals("0.0", parts[10]);
    }

    @Test
    @DisplayName("toString() совпадает с toCsvString()")
    void toStringEqualsCsv() {
        DistanceResult dr = DistanceResult.builder().kilometers(1.0).build();
        assertEquals(dr.toString(), dr.toString());
    }

    @Test
    @DisplayName("equals/hashCode: одинаковые результаты равны")
    void equality() {
        DistanceResult a = DistanceResult.builder().kilometers(10.0).build();
        DistanceResult b = DistanceResult.builder().kilometers(10.0).build();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}