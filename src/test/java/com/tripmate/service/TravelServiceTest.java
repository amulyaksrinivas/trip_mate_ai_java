package com.tripmate.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripmate.entity.Destination;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.SavedDestinationRepository;
import com.tripmate.repository.TripRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TravelServiceTest {
    private DestinationRepository destinations;
    private TravelService travel;

    @BeforeEach
    void setUp() {
        destinations = mock(DestinationRepository.class);
        travel = new TravelService(destinations, mock(TripRepository.class),
                mock(SavedDestinationRepository.class), new ObjectMapper());
    }

    @Test
    void budgetScalesByDaysAndTravelers() {
        TravelService.BudgetRequest request = new TravelService.BudgetRequest(3, 2, 1600, 2400, 1800, 30000);

        var result = travel.budget(request);

        assertEquals(25200L, result.get("total"));
        assertEquals(12600L, result.get("perPerson"));
        assertEquals(4800L, result.get("remaining"));
        assertEquals(Boolean.TRUE, result.get("fitsBudget"));
    }

    @Test
    void planCreatesOneSchedulePerDayAndFlagsOverBudget() {
        Destination coorg = new Destination("Coorg", "Karnataka", "Mountains", "Coffee country",
                "https://example.test/coorg.jpg", "October - March", 7800, 4.9, true,
                "Abbey Falls, Raja's Seat, Madikeri Fort");
        when(destinations.findAll()).thenReturn(List.of(coorg));
        TravelService.PlanRequest request = new TravelService.PlanRequest("Coorg", 3, 2, 10000,
                LocalDate.of(2027, 1, 20), "Nature");

        var result = travel.plan(request);

        assertEquals(3, ((List<?>) result.get("itinerary")).size());
        assertEquals(15600L, result.get("estimatedTotal"));
        assertFalse((Boolean) result.get("fitsBudget"));
        assertTrue(((Number) result.get("remaining")).longValue() < 0);
    }
}
