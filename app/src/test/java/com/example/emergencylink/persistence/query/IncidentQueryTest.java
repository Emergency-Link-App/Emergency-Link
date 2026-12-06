package com.example.emergencylink.persistence.query;

import static org.junit.Assert.*;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentSortOption;
import com.example.emergencylink.objects.IncidentStatus;

import org.junit.Test;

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
        assertEquals(Incident.NO_UNIT, q.getAssignedUnitId());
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
    public void testAssignedUnitIsCarriedToTheQuery() {
        IncidentQuery q = IncidentQuery.BuilderFactory().withAssignedUnit(4).build();

        assertEquals(4, q.getAssignedUnitId());
    }

    @Test
    public void testNoUnitMeansNoUnitFilter() {
        IncidentQuery q = IncidentQuery.BuilderFactory().withAssignedUnit(Incident.NO_UNIT).build();

        assertEquals(Incident.NO_UNIT, q.getAssignedUnitId());
    }

    @Test(expected = InvalidIncidentException.class)
    public void testNegativeUnitIdIsRejected() {
        IncidentQuery.BuilderFactory().withAssignedUnit(-1).build();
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
}