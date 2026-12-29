package com.showdistance.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Центр связи (УС). Содержит координаты и административную привязку.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommunicationCenter {
    private String name;                        // Название УС
    private GeoPoint coordinate;                // Координаты УС
    private String regionalName;                // Название области
    private GeoPoint regionalCenterCoordinate;  // Координаты областного центра
    private String districtName;                // Название района
    private GeoPoint districtCenterCoordinate;  // Координаты районного центра
    private String code;                        // Код УС

    /**
     * Конструктор из строковых полей (10 полей, как в CSV).
     */
    public CommunicationCenter(String name, String coordLat, String coordLon,
                               String regionalName, String regionalLat, String regionalLon,
                               String districtName, String districtLat, String districtLon,
                               String code) {
        this.name = emptyToNull(name);
        this.coordinate = parseGeoPoint(coordLat, coordLon);
        this.regionalName = emptyToNull(regionalName);
        this.regionalCenterCoordinate = parseGeoPoint(regionalLat, regionalLon);
        this.districtName = emptyToNull(districtName);
        this.districtCenterCoordinate = parseGeoPoint(districtLat, districtLon);
        this.code = emptyToNull(code);
    }

    public String toCsvString() {
        return String.join(";",
                nullToEmpty(name),
                lat(coordinate), lon(coordinate),
                nullToEmpty(regionalName),
                lat(regionalCenterCoordinate), lon(regionalCenterCoordinate),
                nullToEmpty(districtName),
                lat(districtCenterCoordinate), lon(districtCenterCoordinate),
                nullToEmpty(code));
    }

    /**
     * Для удобства отладки: toString() возвращает CSV-представление.
     */
    @Override
    public String toString() {
        return toCsvString();
    }

    private static GeoPoint parseGeoPoint(String lat, String lon) {
        // ВАЖНО: если хотя бы одна координата пуста — считаем, что координат нет.
        if (isBlank(lat) || isBlank(lon)) return null;
        try {
            return new GeoPoint(Double.parseDouble(lat.trim()),
                    Double.parseDouble(lon.trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String emptyToNull(String s) {
        return isBlank(s) ? null : s;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String lat(GeoPoint p) {
        return p == null ? "" : String.valueOf(p.latitude());
    }

    private static String lon(GeoPoint p) {
        return p == null ? "" : String.valueOf(p.longitude());
    }
}