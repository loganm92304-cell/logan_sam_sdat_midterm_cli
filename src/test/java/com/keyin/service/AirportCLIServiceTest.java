package com.keyin.service;

import com.keyin.client.HTTPClientService;
import com.keyin.model.Airport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AirportCLIServiceTest {

    @Mock
    private HTTPClientService mockHttpClient;

    private AirportCLIService cliService;

    @BeforeEach
    void setUp() {
        cliService = new AirportCLIService(mockHttpClient);
    }

    @Test
    void testSwitchAirportAndViewArrivalsAndDepartures() throws Exception {
        String airportsJson = "["
                + "{\"id\":1,\"name\":\"St. John's International\",\"code\":\"YYT\"},"
                + "{\"id\":2,\"name\":\"Halifax Stanfield\",\"code\":\"YHZ\"}"
                + "]";
        String arrivalsJson = "[{"
                + "\"id\":50,\"flightNumber\":\"AC602\",\"movementType\":\"ARRIVAL\","
                + "\"scheduledTime\":\"14:30\",\"status\":\"On Time\","
                + "\"airline\":{\"id\":5,\"name\":\"Air Canada\",\"code\":\"AC\"},"
                + "\"gate\":{\"id\":9,\"gateNumber\":\"B4\",\"terminal\":\"1\"},"
                + "\"aircraft\":{\"id\":100,\"type\":\"Boeing 737\",\"airlineName\":\"Air Canada\",\"numberOfPassengers\":180}"
                + "}]";
        String departuresJson = "[{"
                + "\"id\":51,\"flightNumber\":\"WS310\",\"movementType\":\"DEPARTURE\","
                + "\"scheduledTime\":\"16:15\",\"status\":\"Boarding\","
                + "\"airline\":{\"id\":6,\"name\":\"WestJet\",\"code\":\"WS\"},"
                + "\"gate\":{\"id\":11,\"gateNumber\":\"A2\",\"terminal\":\"1\"},"
                + "\"aircraft\":{\"id\":101,\"type\":\"Airbus A320\",\"airlineName\":\"WestJet\",\"numberOfPassengers\":150}"
                + "}]";

        when(mockHttpClient.get("/airports")).thenReturn(airportsJson);
        when(mockHttpClient.get("/api/airports/2/arrivals")).thenReturn(arrivalsJson);
        when(mockHttpClient.get("/api/airports/2/departures")).thenReturn(departuresJson);

        Airport switched = cliService.selectAirportById(2L);
        assertEquals("YHZ", switched.getCode());
        assertEquals(2L, cliService.getSelectedAirport().getId());

        List<String> arrivals = cliService.getArrivalsForAirport(2L);
        assertEquals(1, arrivals.size());
        assertTrue(arrivals.get(0).contains("AC602"));
        assertTrue(arrivals.get(0).contains("Air Canada"));
        assertTrue(arrivals.get(0).contains("Gate B4"));

        List<String> departures = cliService.getDeparturesForAirport(2L);
        assertEquals(1, departures.size());
        assertTrue(departures.get(0).contains("WS310"));
        assertTrue(departures.get(0).contains("WestJet"));
        assertTrue(departures.get(0).contains("Gate A2"));
    }

    @Test
    void testGetAirportsInEachCity() throws Exception {
        String mockJsonResponse = "[{"
                + "\"id\":1,\"name\":\"St. John's\",\"state\":\"NL\",\"population\":110000,"
                + "\"airports\":[{\"id\":10,\"name\":\"St. John's International\",\"code\":\"YYT\"}]"
                + "}]";

        when(mockHttpClient.get("/cities")).thenReturn(mockJsonResponse);

        List<String> result = cliService.getAirportsInEachCity();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains("St. John's"));
        assertTrue(result.get(0).contains("YYT"));
        verify(mockHttpClient, times(1)).get("/cities");
    }

    @Test
    void testGetAircraftPerPassenger() throws Exception {
        String mockJsonResponse = "[{"
                + "\"id\":1,\"firstName\":\"Logan\",\"lastName\":\"Marsh\",\"phoneNumber\":\"709-555-0199\","
                + "\"aircraft\":[{\"id\":100,\"type\":\"Boeing 737\",\"airlineName\":\"Air Canada\",\"numberOfPassengers\":180}]"
                + "}]";

        when(mockHttpClient.get("/passengers")).thenReturn(mockJsonResponse);

        List<String> result = cliService.getAircraftPerPassenger();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains("Logan Marsh"));
        assertTrue(result.get(0).contains("Boeing 737"));
        verify(mockHttpClient, times(1)).get("/passengers");
    }

    @Test
    void testGetAirportsPerAircraft() throws Exception {
        String mockJsonResponse = "[{"
                + "\"id\":100,\"type\":\"Airbus A320\",\"airlineName\":\"WestJet\",\"numberOfPassengers\":150,"
                + "\"airports\":[{\"id\":10,\"name\":\"Halifax Stanfield\",\"code\":\"YHZ\"}]"
                + "}]";

        when(mockHttpClient.get("/aircraft")).thenReturn(mockJsonResponse);

        List<String> result = cliService.getAirportsPerAircraft();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains("Airbus A320"));
        assertTrue(result.get(0).contains("YHZ"));
        verify(mockHttpClient, times(1)).get("/aircraft");
    }

    @Test
    void testGetAirportsUsedByPassengers() throws Exception {
        String mockJsonResponse = "[{"
                + "\"id\":1,\"firstName\":\"Jane\",\"lastName\":\"Doe\",\"phoneNumber\":\"709-555-0100\","
                + "\"aircraft\":[{"
                + "  \"id\":100,\"type\":\"Boeing 737\",\"airlineName\":\"Air Canada\",\"numberOfPassengers\":180,"
                + "  \"airports\":[{\"id\":10,\"name\":\"Toronto Pearson\",\"code\":\"YYZ\"}]"
                + "}]"
                + "}]";

        when(mockHttpClient.get("/passengers")).thenReturn(mockJsonResponse);

        List<String> result = cliService.getAirportsUsedByPassengers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains("Toronto Pearson (YYZ)"));
        verify(mockHttpClient, times(1)).get("/passengers");
    }
}