package com.showdistance.core.service;

import com.showdistance.core.exception.CalculationException;
import com.showdistance.core.exception.ValidationException;

public final class ZoneClassifier {
    private ZoneClassifier() {
    }

    public static String zoneCode(double km) {
        validate(km);
        if (km == 0) return "Зона 0";
        if (km <= 50) return "Зона 1";
        if (km <= 100) return "Зона 2";
        if (km <= 600) return "Зона 3";
        if (km <= 1200) return "Зона 4";
        if (km <= 3000) return "Зона 5";
        if (km <= 5000) return "Зона 6";
        if (km <= 7000) return "Зона 7";
        throw new CalculationException("Неизвестная зона для km=" + km);
    }

    public static String zoneKm(double km) {
        validate(km);
        if (km == 0) return "З0_km";
        if (km <= 50) return "0_50_km";
        if (km <= 100) return "51_100_km";
        if (km <= 600) return "101_600_km";
        if (km <= 1200) return "601_1200_km";
        if (km <= 3000) return "1201_3000_km";
        if (km <= 5000) return "3001_5000_km";
        if (km <= 7000) return "5001_7000_km";
        throw new CalculationException("Неизвестная зона для km=" + km);
    }

    private static void validate(double km) {
        if (Double.isNaN(km)) {
            throw new ValidationException("Расстояние — NaN");
        }
        if (km < 0) {
            throw new ValidationException("Расстояние не может быть отрицательным: " + km);
        }
    }
}