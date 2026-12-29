package gamehub;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Each text row represents one booking. The last two fields record checkout and payment.
public class SessionFile {
    private final Path file;

    public SessionFile(Path file) {
        this.file = file.toAbsolutePath();
    }

    public void save(List<Session> sessions) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Session s : sessions) {
            String row = s.getStation().getId() + "|" + s.getCustomer().getName()
                    + "|" + s.getCustomer().isVip() + "|" + s.getStart()
                    + "|" + s.getPlannedMinutes() + "|" + s.hasExtraController();
            for (Snack snack : Snack.values()) row += "|" + s.count(snack);
            lines.add(row + "|" + (s.isOpen() ? "OPEN" : s.getEnd()) + "|" + s.getPaid());
        }
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "gamehub-", ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public List<Session> load(List<GamingStation> stations) throws IOException {
        List<Session> result = new ArrayList<>();
        if (Files.notExists(file)) return result;

        Set<String> occupied = new HashSet<>();
        int lineNumber = 0;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            lineNumber++;
            try {
                String[] field = line.split("\\|", -1);
                int endIndex = 6 + Snack.values().length;
                if (field.length != endIndex + 2 || !field[2].matches("true|false")
                        || !field[5].matches("true|false")) throw new IllegalArgumentException();

                GamingStation station = null;
                for (GamingStation item : stations) {
                    if (item.getId().equals(field[0])) station = item;
                }
                if (station == null) throw new IllegalArgumentException();
                Customer customer = new Customer(field[1], Boolean.parseBoolean(field[2]));
                Session session = new Session(customer, station, LocalDateTime.parse(field[3]),
                        Integer.parseInt(field[4]), Boolean.parseBoolean(field[5]));
                for (Snack snack : Snack.values()) {
                    session.setCount(snack, Integer.parseInt(field[6 + snack.ordinal()]));
                }
                double paid = Double.parseDouble(field[endIndex + 1]);
                if ("OPEN".equals(field[endIndex])) {
                    if (paid != 0 || !occupied.add(field[0])) throw new IllegalArgumentException();
                } else {
                    session.finish(LocalDateTime.parse(field[endIndex]), paid);
                }
                result.add(session);
            } catch (RuntimeException e) {
                throw new IOException("Invalid booking on line " + lineNumber + " in " + file
                        + ". The file has been left unchanged.", e);
            }
        }
        return result;
    }
}
