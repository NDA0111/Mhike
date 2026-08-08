package com.example.mhike.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidationUtilsTest {
    @Test public void blankCheckTrimsInput() {
        assertTrue(ValidationUtils.isBlank("  "));
        assertTrue(ValidationUtils.isBlank(null));
        assertFalse(ValidationUtils.isBlank("Snowdon"));
    }

    @Test public void positiveDoubleRejectsZeroAndBadText() {
        assertNull(ValidationUtils.parsePositiveDouble("0"));
        assertNull(ValidationUtils.parsePositiveDouble("abc"));
        assertNull(ValidationUtils.parsePositiveDouble("Infinity"));
        assertEquals(4.5, ValidationUtils.parsePositiveDouble("4.5"), 0.001);
    }

}
