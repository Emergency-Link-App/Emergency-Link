package com.example.emergencylink.persistence.query;

import static org.junit.Assert.*;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;

import org.junit.Test;

import java.util.Arrays;

public class IncidentQueryTest {

    @Test
    public void testEmptyBuilderMeansNoFilters() {
        IncidentQuery q = IncidentQuery.BuilderFactory().build();

        assertEquals(0, q.getId());
        assertNull(q.getTitle());
        assertNull(q.getDescription());
        assertNull(q.getLocation());
        assertNull(q.getStatus());
        assertNull(q.getType());
        assertNull(q.getPriority());
        assertTrue(q.getAssignedResponders().isEmpty());
        assertNull(q.getLimit());
        assertEquals(IncidentSortOption.PRIORITY_HIGH_FIRST, q.getSort());
    }

    @Test
    public void testValuesAreCarriedToTheQuery() {
        IncidentQuery q = IncidentQuery.BuilderFactory()
                .withId(5).withTitle("T").withStatus(IncidentStatus.NEW)
                .withLimit(3).withSort(IncidentSortOption.TITLE).build();

        assertEquals(5, q.getId());
        assertEquals("T", q.getTitle());
        assertEquals(IncidentStatus.NEW, q.getStatus());
        assertEquals(Integer.valueOf(3), q.getLimit());
        assertEquals(IncidentSortOption.TITLE, q.getSort());
    }

    @Test
    public void testNullResponderListBecomesEmpty() {
        assertTrue(IncidentQuery.BuilderFactory().withAssignedResponders(null).build()
                .getAssignedResponders().isEmpty());
    }

    @Test
    public void testResponderListIsCopied() {
        java.util.ArrayList<Integer> source = new java.util.ArrayList<>(Arrays.asList(1, 2));
        IncidentQuery q = IncidentQuery.BuilderFactory().withAssignedResponders(source).build();
        source.add(3);

        assertEquals(Arrays.asList(1, 2), q.getAssignedResponders());
    }

    @Test(expected = InvalidIncidentException.class)
    public void testNegativeIdIsRejected() {
        IncidentQuery.BuilderFactory().withId(-1).build();
    }

    @Test(expected = InvalidIncidentException.class)
    public void testEmptyTitleIsRejected() {
        IncidentQuery.BuilderFactory().withTitle("").build();
    }

    @Test(expected = InvalidIncidentException.class)
    public void testEmptyLocationIsRejected() {
        IncidentQuery.BuilderFactory().withLocation("").build();
    }

    @Test(expected = InvalidIncidentException.class)
    public void testZeroLimitIsRejected() {
        IncidentQuery.BuilderFactory().withLimit(0).build();
    }

    @Test(expected = InvalidIncidentException.class)
    public void testResponderIdBelowOneIsRejected() {
        IncidentQuery.BuilderFactory().withAssignedResponders(new java.util.ArrayList<>(Arrays.asList(2, 0))).build();
    }
}