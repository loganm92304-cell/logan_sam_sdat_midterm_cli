package com.keyin.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.keyin.client.HTTPClientService;
import com.keyin.model.*;

import java.util.*;

public class AirportCLIService {
    private final HTTPClientService client;
    private final ObjectMapper objectMapper;
    private Airport selectedAirport;

    public AirportCLIService(HTTPClientService client) {
        this.client = client;
        this.objectMapper = new ObjectMapper();
    }

    public Airport getSelectedAirport() {
        return selectedAirport;
    }

    public void setSelectedAirport(Airport selectedAirport) {
        this.selectedAirport = selectedAirport;
    }

    public List<Airport> getAllAirports() throws Exception {
        String json = client.get("/airports");
        List<Airport> airports = objectMapper.readValue(json, new TypeReference<List<Airport>>() {});
        if (this.selectedAirport == null && airports != null && !airports.isEmpty()) {
            this.selectedAirport = airports.get(0);
        }
        return airports;
    }

    public Airport selectAirportById(Long airportId) throws Exception {
        List<Airport> airports = getAllAirports();
        for (Airport airport : airports) {
            if (Objects.equals(airport.getId(), airportId)) {
                this.selectedAirport = airport;
                return airport;
            }
        }
        throw new IllegalArgumentException("Airport not found with ID: " + airportId);
    }

    public List<String> getArrivalsForAirport(Long airportId) throws Exception {
        String json = client.get("/api/airports/" + airportId + "/arrivals");
        return formatSchedules(json, "Arrival");
    }

    public List<String> getDeparturesForAirport(Long airportId) throws Exception {
        String json = client.get("/api/airports/" + airportId + "/departures");
        return formatSchedules(json, "Departure");
    }

    private List<String> formatSchedules(String json, String label) throws Exception {
        List<FlightSchedule> schedules = objectMapper.readValue(json, new TypeReference<List<FlightSchedule>>() {});
        List<String> lines = new ArrayList<>();
        if (schedules == null || schedules.isEmpty()) {
            lines.add("No " + label.toLowerCase() + "s scheduled.");
            return lines;
        }
        for (FlightSchedule item : schedules) {
            String airlineName = (item.getAirline() != null) ? item.getAirline().getName() : "Unknown Airline";
            String airlineCode = (item.getAirline() != null && item.getAirline().getCode() != null)
                    ? " (" + item.getAirline().getCode() + ")" : "";
            String gateInfo = (item.getGate() != null)
                    ? "Gate " + item.getGate().getGateNumber() + " [Terminal " + item.getGate().getTerminal() + "]"
                    : "Gate TBA";
            String aircraftInfo = (item.getAircraft() != null) ? item.getAircraft().getType() : "Aircraft TBA";
            String timeInfo = (item.getScheduledTime() != null) ? item.getScheduledTime() : "Time TBA";
            String statusInfo = (item.getStatus() != null) ? item.getStatus() : "Scheduled";

            lines.add(String.format(
                    "[%s] Flight %s | %s%s | %s | %s | Time: %s | Status: %s",
                    label,
                    item.getFlightNumber(),
                    airlineName,
                    airlineCode,
                    gateInfo,
                    aircraftInfo,
                    timeInfo,
                    statusInfo
            ));
        }
        return lines;
    }

    // Question 1: What airports are in each city?
    public List<String> getAirportsInEachCity() throws Exception {
        String json = client.get("/cities");
        List<City> cities = objectMapper.readValue(json, new TypeReference<List<City>>() {});
        List<String> results = new ArrayList<>();

        for (City city : cities) {
            StringBuilder sb = new StringBuilder();
            sb.append("City: ").append(city.getName()).append(" -> Airports: ");
            if (city.getAirports() != null && !city.getAirports().isEmpty()) {
                List<String> formatted = new ArrayList<>();
                for (Airport airport : city.getAirports()) {
                    formatted.add(airport.getName() + " (" + airport.getCode() + ")");
                }
                sb.append(String.join(", ", formatted));
            } else {
                sb.append("None");
            }
            results.add(sb.toString());
        }
        return results;
    }

    // Question 2: What aircraft has each passenger flown on?
    public List<String> getAircraftPerPassenger() throws Exception {
        String json = client.get("/passengers");
        List<Passenger> passengers = objectMapper.readValue(json, new TypeReference<List<Passenger>>() {});
        List<String> results = new ArrayList<>();

        for (Passenger passenger : passengers) {
            StringBuilder sb = new StringBuilder();
            sb.append("Passenger: ").append(passenger.getFirstName()).append(" ").append(passenger.getLastName())
                    .append(" -> Aircraft Flown: ");
            if (passenger.getAircraft() != null && !passenger.getAircraft().isEmpty()) {
                List<String> formatted = new ArrayList<>();
                for (Aircraft craft : passenger.getAircraft()) {
                    formatted.add(craft.getType() + " (" + craft.getAirlineName() + ")");
                }
                sb.append(String.join(", ", formatted));
            } else {
                sb.append("None");
            }
            results.add(sb.toString());
        }
        return results;
    }

    // Question 3: What airports does each aircraft take off from and land at?
    public List<String> getAirportsPerAircraft() throws Exception {
        String json = client.get("/aircraft");
        List<Aircraft> aircraftList = objectMapper.readValue(json, new TypeReference<List<Aircraft>>() {});
        List<String> results = new ArrayList<>();

        for (Aircraft craft : aircraftList) {
            StringBuilder sb = new StringBuilder();
            sb.append("Aircraft: ").append(craft.getType()).append(" [").append(craft.getAirlineName()).append("]")
                    .append(" -> Associated Airports: ");
            if (craft.getAirports() != null && !craft.getAirports().isEmpty()) {
                List<String> formatted = new ArrayList<>();
                for (Airport airport : craft.getAirports()) {
                    formatted.add(airport.getName() + " (" + airport.getCode() + ")");
                }
                sb.append(String.join(", ", formatted));
            } else {
                sb.append("None");
            }
            results.add(sb.toString());
        }
        return results;
    }

    // Question 4: What airports have passengers used?
    public List<String> getAirportsUsedByPassengers() throws Exception {
        String json = client.get("/passengers");
        List<Passenger> passengers = objectMapper.readValue(json, new TypeReference<List<Passenger>>() {});
        Set<String> usedAirports = new LinkedHashSet<>();

        for (Passenger passenger : passengers) {
            if (passenger.getAircraft() != null) {
                for (Aircraft craft : passenger.getAircraft()) {
                    if (craft.getAirports() != null) {
                        for (Airport airport : craft.getAirports()) {
                            usedAirports.add(airport.getName() + " (" + airport.getCode() + ")");
                        }
                    }
                }
            }
        }
        return new ArrayList<>(usedAirports);
    }
}