package gamehub;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        boolean console = GraphicsEnvironment.isHeadless()
                || (args.length > 0 && args[0].equals("--console"));
        try {
            if (args.length > 0 && args[0].equals("--demo")) {
                System.out.println(demo());
                return;
            }
            SessionFile file = new SessionFile(Paths.get("data", "gamehub.txt"));
            GameHub hub = new GameHub(file);
            if (console) {
                new ConsoleMenu(hub).run();
            } else {
                SwingUtilities.invokeLater(() -> openWindow(hub));
            }
        } catch (IOException e) {
            if (console) System.err.println(e.getMessage());
            else JOptionPane.showMessageDialog(null, e.getMessage(), "GameHub data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void openWindow(GameHub hub) {
        JFrame frame = new JFrame("GameHub - Gaming Zone Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dashboard dashboard = new Dashboard(hub);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        Dimension size = dashboard.getPreferredSize();
        if (screen.width < size.width + 30 || screen.height < size.height + 60) {
            JScrollPane scroll = new JScrollPane(dashboard);
            scroll.getVerticalScrollBar().setUnitIncrement(20);
            scroll.setPreferredSize(new Dimension(Math.min(screen.width - 24, size.width + 22),
                    Math.min(screen.height - 58, size.height + 22)));
            frame.setContentPane(scroll);
        } else {
            frame.setContentPane(dashboard);
        }
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // This temporary hub has no data file. The example cannot affect real sales.
    public static String demo() throws IOException {
        GameHub demo = new GameHub();
        LocalDateTime start = LocalDate.now().atTime(15, 0);
        GamingStation ps = demo.getStations().get(3);
        demo.bookStation(new Customer("Ali", false), ps, 90, true, start);
        String message = "15:00   Ali books PlayStation 1 with a second controller.\n";
        try {
            demo.bookStation(new Customer("Sara", false), ps, 0, false, start.plusMinutes(5));
        } catch (BookingException e) {
            message += "15:05   Second booking blocked. " + e.getMessage() + "\n";
        }
        Bill bill = demo.checkout(ps, start.plusMinutes(90));
        return message + "16:30   Checkout. PlayStation 1 is free again.\n\n" + bill
                + "\n\n90 minutes of play without extras\n"
                + "PC   " + Bill.money(demo.getStations().get(0).calculateBill(90))
                + "     PS   " + Bill.money(ps.calculateBill(90))
                + "     Xbox   " + Bill.money(demo.getStations().get(5).calculateBill(90))
                + "\n\nPractice only. Your bookings and revenue stay unchanged.";
    }
}
