package com.keyin;

import com.keyin.client.HTTPClientService;
import com.keyin.model.Airport;
import com.keyin.service.AirportCLIService;

import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        String baseUrl = "http://localhost:8080";
        if (args.length > 0) {
            baseUrl = args[0];
        }

        HTTPClientService httpClient = new HTTPClientService(baseUrl);
        AirportCLIService cliService = new AirportCLIService(httpClient);
        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================================");
        System.out.println("    AIRPORT, AIRLINE, GATE & FLIGHT SCHEDULE CLI  ");
        System.out.println("==================================================");
        System.out.println("Connected API Base URL: " + baseUrl);

        boolean running = true;
        while (running) {
            Airport current = cliService.getSelectedAirport();
            String activeLabel = (current != null)
                    ? current.getName() + " (" + current.getCode() + ", ID: " + current.getId() + ")"
                    : "None selected";

            System.out.println("\nActive Airport: " + activeLabel);
            System.out.println("Select an option:");
            System.out.println("1. Switch active airport");
            System.out.println("2. View ARRIVALS for active airport (Airline, Gate, Status)");
            System.out.println("3. View DEPARTURES for active airport (Airline, Gate, Status)");
            System.out.println("4. What airports are in each city?");
            System.out.println("5. What aircraft has each passenger flown on?");
            System.out.println("6. What airports does each aircraft take off from and land at?");
            System.out.println("7. What airports have passengers used?");
            System.out.println("8. Exit");
            System.out.print("> ");

            String input = scanner.nextLine().trim();
            try {
                switch (input) {
                    case "1":
                        List<Airport> airports = cliService.getAllAirports();
                        if (airports.isEmpty()) {
                            System.out.println("No airports returned by the API.");
                            break;
                        }
                        System.out.println("\n--- Available Airports ---");
                        for (Airport a : airports) {
                            System.out.println("ID " + a.getId() + ": " + a.getName() + " (" + a.getCode() + ")");
                        }
                        System.out.print("Enter Airport ID to switch to: ");
                        Long chosenId = Long.parseLong(scanner.nextLine().trim());
                        Airport switched = cliService.selectAirportById(chosenId);
                        System.out.println("Switched active airport to: " + switched.getName() + " (" + switched.getCode() + ")");
                        break;
                    case "2":
                        Airport arrAirport = ensureAirportSelected(cliService, scanner);
                        if (arrAirport != null) {
                            System.out.println("\n--- Arrivals at " + arrAirport.getName() + " (" + arrAirport.getCode() + ") ---");
                            cliService.getArrivalsForAirport(arrAirport.getId()).forEach(line -> System.out.println(line));
                        }
                        break;
                    case "3":
                        Airport depAirport = ensureAirportSelected(cliService, scanner);
                        if (depAirport != null) {
                            System.out.println("\n--- Departures from " + depAirport.getName() + " (" + depAirport.getCode() + ") ---");
                            cliService.getDeparturesForAirport(depAirport.getId()).forEach(line -> System.out.println(line));
                        }
                        break;
                    case "4":
                        System.out.println("\n--- Airports in Each City ---");
                        cliService.getAirportsInEachCity().forEach(item -> System.out.println(item));
                        break;
                    case "5":
                        System.out.println("\n--- Aircraft Flown by Each Passenger ---");
                        cliService.getAircraftPerPassenger().forEach(item -> System.out.println(item));
                        break;
                    case "6":
                        System.out.println("\n--- Airports per Aircraft ---");
                        cliService.getAirportsPerAircraft().forEach(item -> System.out.println(item));
                        break;
                    case "7":
                        System.out.println("\n--- Airports Used by Passengers ---");
                        cliService.getAirportsUsedByPassengers().forEach(item -> System.out.println(item));
                        break;
                    case "8":
                        running = false;
                        System.out.println("Exiting CLI application. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose between 1 and 8.");
                }
            } catch (Exception e) {
                System.err.println("Error processing request: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static Airport ensureAirportSelected(AirportCLIService cliService, Scanner scanner) throws Exception {
        if (cliService.getSelectedAirport() != null) {
            return cliService.getSelectedAirport();
        }
        List<Airport> airports = cliService.getAllAirports();
        if (airports.isEmpty()) {
            System.out.println("No airports available.");
            return null;
        }
        System.out.println("Select an airport ID:");
        for (Airport a : airports) {
            System.out.println("ID " + a.getId() + ": " + a.getName() + " (" + a.getCode() + ")");
        }
        Long id = Long.parseLong(scanner.nextLine().trim());
        return cliService.selectAirportById(id);
    }
}