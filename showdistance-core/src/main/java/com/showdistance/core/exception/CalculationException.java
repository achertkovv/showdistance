package com.showdistance.core.exception;

/**
 * Ошибка на этапе вычисления: стратегия вернула NaN/Infinity,
 * расстояние вышло за пределы зон и т.п.
 */
public class CalculationException extends ShowDistanceException {
    public CalculationException(String message) {
        super(message);
    }
}
