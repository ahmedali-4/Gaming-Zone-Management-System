package gamehub;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Scanner;

// An alternative view of the same objects used by the Swing window.
public class ConsoleMenu {
    private final GameHub hub;
    private final Scanner input = new Scanner(System.in);

    public ConsoleMenu(GameHub hub) {
        this.hub = hub;
    }

    private String ask(String question) {
        System.out.print(question + " > ");
        return input.nextLine().trim();
    }

    private boolean yes(String question) {
        while (true) {
            String reply = ask(question + " (y/n)");
            if (reply.equalsIgnoreCase("y") || reply.equalsIgnoreCase("yes")) return true;
            if (reply.equalsIgnoreCase("n") || reply.equalsIgnoreCase("no")) return false;
            System.out.println("Enter y or n.");
        }
    }

    private void stations() {
        int number = 1;
        for (GamingStation station : hub.getStations()) {
            Session s = hub.active(station);
            String status = s == null ? "Free" : s.getCustomer().getName() + "   " + s.clock(LocalDateTime.now());
            System.out.printf("%d   %-16s %-15s %s%n", number++, station,
                    Bill.money(station.calculateBill(60)) + "/h", status);
        }
    }

    private GamingStation choose() {
        stations();
        int number = Integer.parseInt(ask("Station number"));
        if (number < 1 || number > hub.getStations().size()) {
            throw new BookingException("Select a station from the list.");
        }
        return hub.getStations().get(number - 1);
    }

    private void book() throws IOException {
        GamingStation station = choose();
        if (hub.active(station) != null) throw new BookingException("Station already occupied.");
        Customer customer = new Customer(ask("Customer name"), yes("VIP membership"));
        boolean extra = station.supportsController() && yes("Second controller for PKR 50");
        int plan = Integer.parseInt(ask("Minutes (0 for open play, 30, 60 or 120)"));
        if (plan != 0 && plan != 30 && plan != 60 && plan != 120) {
            throw new BookingException("Select 0, 30, 60 or 120.");
        }
        if (plan == 0 && !extra) hub.bookStation(customer, station);
        else hub.bookStation(customer, station, plan, extra, LocalDateTime.now());
        System.out.println("Started " + station + " for " + customer.getName());
    }

    private void checkout() throws IOException {
        GamingStation station = choose();
        Session session = hub.active(station);
        if (session == null) throw new BookingException("This station is already free.");
        if (yes("Check out " + session.getCustomer().getName() + " on " + station + "?")) {
            System.out.println(hub.checkout(station, LocalDateTime.now()));
        }
    }

    private void report() {
        LocalDate today = LocalDate.now();
        for (Session s : hub.history()) {
            if (s.getEnd().toLocalDate().equals(today)) {
                System.out.println(s.getCustomer().getName() + "   " + s.getStation()
                        + "   " + Bill.money(s.getPaid()));
            }
        }
        System.out.println("Today's revenue   " + Bill.money(hub.revenueOn(today)));
    }

    public void run() throws IOException {
        System.out.println("GAMEHUB   /   Gaming Zone Management");
        stations();
        while (true) {
            System.out.println("\n1  Stations     2  Start session    3  Check out");
            System.out.println("4  Revenue      5  Classroom demo   0  Exit");
            try {
                switch (ask("Choose")) {
                    case "1": stations(); break;
                    case "2": book(); break;
                    case "3": checkout(); break;
                    case "4": report(); break;
                    case "5": System.out.println(Main.demo()); break;
                    case "0": return;
                    default: System.out.println("Choose a number from 0 to 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            } catch (BookingException e) {
                System.out.println(e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }
}
