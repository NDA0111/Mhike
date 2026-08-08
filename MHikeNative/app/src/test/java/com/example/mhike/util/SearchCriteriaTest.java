package com.example.mhike.util;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SearchCriteriaTest {
    @Test public void combinesOnlyProvidedFilters() {
        SearchCriteria criteria = new SearchCriteria("Snow", "", "8.5", "2026-08-02");
        assertEquals("LOWER(name) LIKE ? ESCAPE '\\' AND length_km = ? AND hike_date = ?",
                criteria.getSelection());
        assertArrayEquals(new String[]{"%snow%", "8.5", "2026-08-02"},
                criteria.getSelectionArgs());
    }

    @Test public void escapesLikeWildcardsAsLiteralText() {
        SearchCriteria criteria = new SearchCriteria("50%_off\\path", "", "", "");
        assertArrayEquals(new String[]{"%50\\%\\_off\\\\path%"}, criteria.getSelectionArgs());
    }

    @Test public void emptyCriteriaHasNoSelection() {
        SearchCriteria criteria = new SearchCriteria("", "", "", "");
        assertNull(criteria.getSelection());
        assertArrayEquals(new String[0], criteria.getSelectionArgs());
    }
}
