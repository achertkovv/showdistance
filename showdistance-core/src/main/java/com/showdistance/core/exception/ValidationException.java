package com.showdistance.core.exception;

/**
 * Неверные входные данные: null-центр, отрицательное расстояние,
 * отсутствующая координата и т.п.
 */
public class ValidationException extends ShowDistanceException {
    public ValidationException(String message) {
        super(message);
    }
}