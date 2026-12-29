package com.showdistance.core.model;

/**
 * Точка на земной поверхности: широта и долгота в градусах.
 * Аналог GeoCoordinatePortable из C#.
 * Для учебного проекта это прозрачно: видно, как хранятся координаты, и не нужно разбираться в сторонних API.
 * Если позже понадобится более сложная геометрия, можно перейти на Spatial4j или geospacial
 * record — неизменяемый носитель данных:
 * - поля final;
 * - публичный канонический конструктор GeoPoint(double, double);
 * - геттеры latitude() и longitude();
 * - equals/hashCode/toString.
 */
public record GeoPoint(double latitude, double longitude) {

    @Override
    public String toString() {
        return latitude + "," + longitude;
    }
}
