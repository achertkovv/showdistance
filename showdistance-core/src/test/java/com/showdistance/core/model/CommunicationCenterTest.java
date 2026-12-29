package com.showdistance.core.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CommunicationCenter — модель УС")
class CommunicationCenterTest {

    @Test
    @DisplayName("Конструктор с GeoPoint сохраняет все поля")
    void geoPointConstructor() {
        GeoPoint coord = new GeoPoint(55.7558, 37.6173);
        CommunicationCenter cc = new CommunicationCenter(
                "УС-1", coord, "Московская", coord,
                "Химкинский", new GeoPoint(55.8970, 37.4297), "CODE-1");

        assertEquals("УС-1", cc.getName());
        assertEquals(coord, cc.getCoordinate());
        assertEquals("Московская", cc.getRegionalName());
        assertEquals(coord, cc.getRegionalCenterCoordinate());
        assertEquals("Химкинский", cc.getDistrictName());
        assertEquals(new GeoPoint(55.8970, 37.4297), cc.getDistrictCenterCoordinate());
        assertEquals("CODE-1", cc.getCode());
    }

    @Test
    @DisplayName("Конструктор из строк разбирает координаты")
    void stringConstructorParsesCoords() {
        CommunicationCenter cc = new CommunicationCenter(
                "УС-1", "55.7558", "37.6173",
                "Московская", "55.7558", "37.6173",
                null, "", "", "CODE-1");

        assertNotNull(cc.getCoordinate());
        assertEquals(55.7558, cc.getCoordinate().latitude());
        assertEquals(37.6173, cc.getCoordinate().longitude());
        assertNull(cc.getDistrictName());
        assertNull(cc.getDistrictCenterCoordinate());
    }

    @Test
    @DisplayName("Пустые строки координат → null")
    void emptyCoordsToNull() {
        CommunicationCenter cc = new CommunicationCenter(
                "УС-1", "", "", "Московская", "", "", null, "", "", "CODE");
        assertNull(cc.getCoordinate());
        assertNull(cc.getRegionalCenterCoordinate());
        assertNull(cc.getDistrictCenterCoordinate());
    }

    @Test
    @DisplayName("Невалидные координаты → null, не исключение")
    void invalidCoordsToNull() {
        CommunicationCenter cc = new CommunicationCenter(
                "УС-1", "abc", "def", "Московская", "1", "2", null, "", "", "CODE");
        assertNull(cc.getCoordinate());
        assertNotNull(cc.getRegionalCenterCoordinate());
    }

    @Test
    @DisplayName("toCsvString() — 10 полей, разделитель ';'")
    void csvFormat() {
        CommunicationCenter cc = new CommunicationCenter(
                "УС-1", new GeoPoint(55.0, 37.0),
                "Московская", new GeoPoint(55.1, 37.1),
                null, null, "CODE");

        String csv = cc.toCsvString();

        // Полная строка: districtName, distCenterLat, distCenterLon пусты →
        // четыре ';' подряд между "37.1" и "CODE".
        assertEquals("УС-1;55.0;37.0;Московская;55.1;37.1;;;;CODE", csv);

        // Структурная проверка: ровно 10 полей
        String[] parts = csv.split(";", -1);
        assertEquals(10, parts.length);
        assertEquals("УС-1",       parts[0]);
        assertEquals("55.0",       parts[1]);
        assertEquals("37.0",       parts[2]);
        assertEquals("Московская", parts[3]);
        assertEquals("55.1",       parts[4]);
        assertEquals("37.1",       parts[5]);
        assertEquals("",           parts[6]);   // districtName = null
        assertEquals("",           parts[7]);   // distCenterLat = null
        assertEquals("",           parts[8]);   // distCenterLon = null
        assertEquals("CODE",       parts[9]);
    }

    @Test
    @DisplayName("toString() совпадает с toCsvString()")
    void toStringEqualsCsv() {
        CommunicationCenter cc = new CommunicationCenter(
                "УС-1", new GeoPoint(55.0, 37.0),
                "Московская", new GeoPoint(55.0, 37.0), null, null, "CODE");
        assertEquals(cc.toCsvString(), cc.toString());
    }

    @Test
    @DisplayName("equals: одинаковые поля → равны")
    void equalsSameFields() {
        CommunicationCenter a = make();
        CommunicationCenter b = make();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    @DisplayName("equals: разные имена → не равны")
    void equalsDifferentName() {
        CommunicationCenter a = make();
        CommunicationCenter b = make();
        b.setName("Другое");
        assertNotEquals(a, b);
    }

    @Test
    @DisplayName("Сеттеры работают (Lombok @Data)")
    void settersWork() {
        CommunicationCenter cc = new CommunicationCenter();
        cc.setName("X");
        cc.setCode("Y");
        assertEquals("X", cc.getName());
        assertEquals("Y", cc.getCode());
    }

    private CommunicationCenter make() {
        GeoPoint p = new GeoPoint(55.0, 37.0);
        return new CommunicationCenter("УС-1", p, "Московская", p, null, null, "CODE");
    }
}