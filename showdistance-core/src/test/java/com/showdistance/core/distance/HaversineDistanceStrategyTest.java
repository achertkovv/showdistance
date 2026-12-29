package com.showdistance.core.distance;

import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HaversineDistanceStrategy")
class HaversineDistanceStrategyTest {

    private final HaversineDistanceStrategy strategy = new HaversineDistanceStrategy();

    private static final GeoPoint MOSCOW = new GeoPoint(55.7558, 37.6173);
    private static final GeoPoint SPB    = new GeoPoint(59.9343, 30.3351);

    @Test
    @DisplayName("Расстояние Москва — СПб ≈ 635 км")
    void moscowSpb() {
        double km = strategy.calculate(MOSCOW, SPB);
        assertEquals(635.0, km, 5.0, "ожидается около 635 км");
    }

    @Test
    @DisplayName("Расстояние от точки до себя = 0")
    void samePointZero() {
        assertEquals(0.0, strategy.calculate(MOSCOW, MOSCOW), 0.0001);
    }

    @Test
    @DisplayName("Симметрия: A→B = B→A")
    void symmetry() {
        assertEquals(strategy.calculate(MOSCOW, SPB),
                strategy.calculate(SPB, MOSCOW), 0.0001);
    }

    @Test
    @DisplayName("Расстояние неотрицательно")
    void nonNegative() {
        assertTrue(strategy.calculate(MOSCOW, SPB) >= 0);
    }

    @Test
    @DisplayName("Малое расстояние (~1 км) считается точно")
    void smallDistance() {
        // 0.009° широты ≈ 1 км
        GeoPoint a = new GeoPoint(55.7558, 37.6173);
        GeoPoint b = new GeoPoint(55.7648, 37.6173);
        assertEquals(1.0, strategy.calculate(a, b), 0.1);
    }

    @Test
    @DisplayName("Экватор: 1° долготы ≈ 111 км")
    void equatorOneDegree() {
        GeoPoint a = new GeoPoint(0.0, 0.0);
        GeoPoint b = new GeoPoint(0.0, 1.0);
        assertEquals(111.2, strategy.calculate(a, b), 1.0);
    }

    @Test
    @DisplayName("Полюса: 180° долготы = половина окружности Земли")
    void poleToPole() {
        GeoPoint north = new GeoPoint(90.0, 0.0);
        GeoPoint south = new GeoPoint(-90.0, 0.0);
        // ~половина длины меридиана ≈ 20015 км
        assertEquals(20015.0, strategy.calculate(north, south), 10.0);
    }
}
