package com.showdistance.core.distance;

import com.showdistance.core.model.GeoPoint;

/**
 * «Стратегия» — для алгоритма расстояния (DistanceStrategy).
 * Стратегия расчета расстояния между двумя точками.
 */
public interface DistanceStrategy {
    /**
     * @return расстояние в километрах
     */
    double calculate(GeoPoint from, GeoPoint to);
}
