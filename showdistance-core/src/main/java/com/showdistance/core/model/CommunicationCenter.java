package com.showdistance.core.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Центр связи (УС). Содержит координаты и административную привязку.
 * Аннотации Jackson:
 * - @JsonCreator на конструкторе с GeoPoint — Jackson использует именно
 * этот конструктор при десериализации из JSON/XML.
 * - @JsonProperty на каждом параметре — имя поля в JSON/XML.
 * Второй конструктор (из строк, для CSV) Jackson НЕ использует, потому что
 *
 * @JsonCreator явно указывает на другой конструктор.
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommunicationCenter {

    private String name;                        // Название УС
    private GeoPoint coordinate;                // Координаты УС
    private String regionalName;                // Название области
    private GeoPoint regionalCenterCoordinate;  // Координаты областного центра
    private String districtName;                // Название района
    private GeoPoint districtCenterCoordinate;  // Координаты районного центра
    private String code;                        // Код УС

    /**
     * Конструктор с GeoPoint — используется Jackson при десериализации.
     * Зачем @JsonCreator:
     * Jackson видит в классе НЕСКОЛЬКО конструкторов (этот и из строк).
     * Без @JsonCreator он не знает, какой выбрать. @JsonCreator говорит:
     * «вот этот — основной».
     * Зачем @JsonProperty на каждом параметре:
     * По умолчанию имена параметров конструктора не сохраняются в байт-коде
     * (если не передан флаг -parameters компилятору). Тогда Jackson
     * не смог бы сопоставить JSON-поле "name" с параметром name.
     */
    @JsonCreator
    public CommunicationCenter(
            @JsonProperty("name") String name,
            @JsonProperty("coordinate") GeoPoint coordinate,
            @JsonProperty("regionalName") String regionalName,
            @JsonProperty("regionalCenterCoordinate") GeoPoint regionalCenterCoordinate,
            @JsonProperty("districtName") String districtName,
            @JsonProperty("districtCenterCoordinate") GeoPoint districtCenterCoordinate,
            @JsonProperty("code") String code) {
        this.name = name;
        this.coordinate = coordinate;
        this.regionalName = regionalName;
        this.regionalCenterCoordinate = regionalCenterCoordinate;
        this.districtName = districtName;
        this.districtCenterCoordinate = districtCenterCoordinate;
        this.code = code;
    }

    /**
     * Конструктор из строковых полей (10 полей, как в CSV).
     */
    public CommunicationCenter(String name, String coordinateLat, String coordinateLon,
                               String regionalName, String regionalLat, String regionalLon,
                               String districtName, String districtLat, String districtLon,
                               String code) {
        this.name = emptyToNull(name);
        this.coordinate = parseGeoPoint(coordinateLat, coordinateLon);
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