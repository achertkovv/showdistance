package com.showdistance.core.classification;

import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ClassificationResult — результат классификации")
class ClassificationResultTest {

    private static final GeoPoint A = new GeoPoint(55.0, 37.0);
    private static final GeoPoint B = new GeoPoint(59.0, 30.0);

    @Test
    @DisplayName("of() возвращает ненулевой результат")
    void ofFactory() {
        ClassificationResult r = ClassificationResult.of("L1", "L2", A, B);
        assertEquals("L1", r.labelOne());
        assertEquals("L2", r.labelTwo());
        assertEquals(A, r.pointOne());
        assertEquals(B, r.pointTwo());
        assertFalse(r.zero());
    }

    @Test
    @DisplayName("zero() возвращает нулевой результат")
    void zeroFactory() {
        ClassificationResult r = ClassificationResult.zero("L1", "L2", A, B);
        assertTrue(r.zero());
        assertEquals("L1", r.labelOne());
        assertEquals(B, r.pointTwo());
    }

    @Test
    @DisplayName("equals/hashCode для of()")
    void equalsForOf() {
        assertEquals(ClassificationResult.of("a", "b", A, B),
                ClassificationResult.of("a", "b", A, B));
        assertNotEquals(ClassificationResult.of("a", "b", A, B),
                ClassificationResult.of("a", "b", A, A));
    }
}