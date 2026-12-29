package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;

/**
 * Базовый класс с общими вспомогательными методами.
 */
public abstract class BaseClassificationRule implements ClassificationRule {

    protected boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    protected String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    /** Сравнение областей без учёта регистра. */
    protected boolean sameRegion(CommunicationCenter a, CommunicationCenter b) {
        return nullToEmpty(a.getRegionalName())
                .equalsIgnoreCase(nullToEmpty(b.getRegionalName()));
    }

    /** Сравнение районов без учёта регистра. */
    protected boolean sameDistrict(CommunicationCenter a, CommunicationCenter b) {
        return nullToEmpty(a.getDistrictName())
                .equalsIgnoreCase(nullToEmpty(b.getDistrictName()));
    }

    /**
     * Если район задан — берём район, иначе область.
     */
    protected String labelOf(CommunicationCenter c) {
        return isBlank(c.getDistrictName()) ? c.getRegionalName() : c.getDistrictName();
    }

    /**
     * Точка: если район задан — берём районный центр, иначе областной.
     */
    protected GeoPoint pointOf(CommunicationCenter c) {
        return isBlank(c.getDistrictName())
                ? c.getRegionalCenterCoordinate()
                : c.getDistrictCenterCoordinate();
    }
}
