package com.showdistance.core.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GeoPoint — record с координатами")
class GeoPointTest {

    @Test
    @DisplayName("Канонический конструктор и геттеры")
    void canonicalConstructor() {
        GeoPoint p = new GeoPoint(55.7558, 37.6173);
        assertEquals(55.7558, p.latitude());
        assertEquals(37.6173, p.longitude());
    }

    @Test
    @DisplayName("toString() возвращает 'lat,lon'")
    void toStringFormat() {
        assertEquals("55.7558,37.6173", new GeoPoint(55.7558, 37.6173).toString());
    }

    @Test
    @DisplayName("equals/hashCode: одинаковые координаты равны")
    void equalWhenSameCoords() {
        GeoPoint a = new GeoPoint(10.0, 20.0);
        GeoPoint b = new GeoPoint(10.0, 20.0);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    @DisplayName("equals: разные координаты — не равны")
    void notEqualWhenDifferent() {
        assertNotEquals(new GeoPoint(10.0, 20.0), new GeoPoint(10.0, 21.0));
        assertNotEquals(new GeoPoint(10.0, 20.0), new GeoPoint(11.0, 20.0));
    }
}
