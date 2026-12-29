package gamehub;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GameHub {
    private final List<GamingStation> stations = Collections.unmodifiableList(Arrays.asList(
            new GamingPC(1), new GamingPC(2), new GamingPC(3),
            new PlayStation(1), new PlayStation(2), new Xbox(1), new Xbox(2)));
    private List<Session> sessions = new ArrayList<>();
    private final SessionFile file;

    // The classroom demo uses its own in-memory records.
    public GameHub() {
        file = null;
    }

    public GameHub(SessionFile file) throws IOException {
        this.file = file;
        sessions = file.load(stations);
    }

    public List<GamingStation> getStations() {
        return stations;
    }

    public Session active(GamingStation station) {
        for (Session session : sessions) {
            if (session.isOpen() && session.getStation() == station) return session;
        }
        return null;
    }

    private void requireFree(GamingStation station) {
        if (!stations.contains(station)) throw new BookingException("Unknown station.");
        if (active(station) != null) throw new BookingException(station + " is already occupied.");
    }

    private Session requireActive(GamingStation station) {
        Session session = active(station);
        if (session == null) throw new BookingException(station + " is free.");
        return session;
    }

    // Save a proposed list before replacing the current one.
    private void commit(Session previous, Session updated) throws IOException {
        List<Session> next = new ArrayList<>(sessions);
        if (previous == null) next.add(updated);
        else next.set(next.indexOf(previous), updated);
        if (file != null) file.save(next);
        sessions = next;
    }

    // Method overloading: open play needs only the customer and station.
    public void bookStation(Customer customer, GamingStation station) throws IOException {
        bookStation(customer, station, 0, false, LocalDateTime.now());
    }

    public void bookStation(Customer customer, GamingStation station, int minutes,
            boolean extra, LocalDateTime start) throws IOException {
        requireFree(station);
        commit(null, new Session(customer, station, start, minutes, extra));
    }

    public void changeSnack(GamingStation station, Snack snack, int change) throws IOException {
        Session old = requireActive(station);
        Session updated = new Session(old);
        updated.setCount(snack, old.count(snack) + change);
        commit(old, updated);
    }

    public void extend(GamingStation station) throws IOException {
        Session old = requireActive(station);
        Session updated = new Session(old);
        updated.extend();
        commit(old, updated);
    }

    public void move(GamingStation from, GamingStation to) throws IOException {
        Session old = requireActive(from);
        requireFree(to);
        Session updated = new Session(old);
        updated.moveTo(to);
        commit(old, updated);
    }

    public Bill checkout(GamingStation station, LocalDateTime end) throws IOException {
        Session old = requireActive(station);
        Bill bill = old.billAt(end);
        Session closed = new Session(old);
        closed.finish(end, bill.getAmountDue());
        commit(old, closed);
        return bill;
    }

    public List<Session> history() {
        List<Session> result = new ArrayList<>();
        for (Session session : sessions) if (!session.isOpen()) result.add(session);
        result.sort((a, b) -> b.getEnd().compareTo(a.getEnd()));
        return result;
    }

    public double revenueOn(LocalDate date) {
        double total = 0;
        for (Session s : sessions) {
            if (!s.isOpen() && s.getEnd().toLocalDate().equals(date)) total += s.getPaid();
        }
        return Bill.round(total);
    }
}
