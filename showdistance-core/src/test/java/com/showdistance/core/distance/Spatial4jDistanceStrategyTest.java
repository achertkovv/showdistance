package com.showdistance.core.distance;

import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Spatial4jDistanceStrategy (Vincenty через Spatial4j)")
class Spatial4jDistanceStrategyTest {

    private final Spatial4jDistanceStrategy strategy = new Spatial4jDistanceStrategy();

    private static final GeoPoint MOSCOW = new GeoPoint(55.7558, 37.6173);
    private static final GeoPoint SPB    = new GeoPoint(59.9343, 30.3351);

    @Test
    @DisplayName("Расстояние Москва — СПб ≈ 635 км")
    void moscowSpb() {
        assertEquals(635.0, strategy.calculate(MOSCOW, SPB), 5.0);
    }

    @Test
    @DisplayName("Расстояние от точки до себя = 0")
    void samePointZero() {
        assertEquals(0.0, strategy.calculate(MOSCOW, MOSCOW), 0.001);
    }

    @Test
    @DisplayName("Симметрия: A→B = B→A")
    void symmetry() {
        assertEquals(strategy.calculate(MOSCOW, SPB),
                strategy.calculate(SPB, MOSCOW), 0.001);
    }

    @Test
    @DisplayName("Результат неотрицателен")
    void nonNegative() {
        assertTrue(strategy.calculate(MOSCOW, SPB) >= 0);
    }

    @Test
    @DisplayName("Результат согласуется с Haversine в пределах 5 км")
    void consistentWithHaversine() {
        HaversineDistanceStrategy h = new HaversineDistanceStrategy();
        double diff = Math.abs(h.calculate(MOSCOW, SPB) - strategy.calculate(MOSCOW, SPB));
        assertTrue(diff < 5.0, "разница между Haversine и Vincenty должна быть < 5 км, а была " + diff);
    }
}
