package com.example.emergencylink.business.util;

import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;

import org.junit.Test;

public class StringsTest {

    @Test
    public void testisBlankWithEmptySpacesFunctions(){
        assertTrue(Strings.isBlank(""));
        assertTrue(Strings.isBlank(" "));
        assertTrue(Strings.isBlank("\n"));
        assertTrue(Strings.isBlank(null));
    }

    @Test
    public void testIsBlankFailsWhenNotBlank(){
        assertFalse(Strings.isBlank("Hello there"));
        assertFalse(Strings.isBlank("..."));
        assertFalse(Strings.isBlank("  Hello there  "));
        assertFalse(Strings.isBlank("Hello \n there"));
        assertFalse(Strings.isBlank("Hello@ there"));
    }
}
