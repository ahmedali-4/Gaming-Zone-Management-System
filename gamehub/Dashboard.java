package gamehub;

import static gamehub.Theme.*;

import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class Dashboard extends JPanel {
    private static final long serialVersionUID = 1L;
    private final GameHub hub;
    private GamingStation selected;
    private final JPanel details = panel(new BorderLayout(0, 14));
    private final JLabel available = text("", 14, GREEN);
    private final JLabel revenue = text("", 15, GREEN);
    private final List<JButton> rows = new ArrayList<>();
    private final List<JLabel> statuses = new ArrayList<>();
    private final Timer timer = new Timer(1000, event -> refresh());
    private JLabel clock;
    private JLabel total;

    public Dashboard(GameHub hub) {
        this.hub = hub;
        setLayout(new BorderLayout(20, 20));
        setBackground(BG);
        setBorder(new EmptyBorder(20, 26, 24, 26));
        setPreferredSize(new Dimension(1000, 616));
        add(header(), BorderLayout.NORTH);
        JPanel body = panel(new GridLayout(1, 2, 20, 0));
        body.add(stationList());
        details.setOpaque(true);
        details.setBackground(PANEL);
        details.setBorder(new EmptyBorder(20, 24, 22, 24));
        body.add(details);
        add(body, BorderLayout.CENTER);
        select(hub.getStations().get(0));
    }

    @Override public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    private JPanel header() {
        JPanel brand = panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.add(text("Game", 29, WHITE));
        brand.add(text("Hub", 29, LILAC));
        JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.add(revenue);
        JButton demo = button("Class demo", SOFT);
        demo.addActionListener(e -> perform(() -> message("Classroom demo", Main.demo())));
        actions.add(demo);
        JButton history = button("History", SOFT);
        history.addActionListener(e -> showHistory());
        actions.add(history);
        return row(brand, actions);
    }

    private JPanel stationList() {
        JPanel left = panel(new BorderLayout(0, 12));
        left.add(row(text("Stations", 20, WHITE), available), BorderLayout.NORTH);
        JPanel list = panel(new GridLayout(0, 1, 0, 7));
        for (GamingStation station : hub.getStations()) {
            JButton item = button("", PANEL);
            item.setLayout(new BorderLayout(12, 0));
            String tag = station.getId().substring(0, 2);
            Color accent = tag.equals("PC") ? BLUE : tag.equals("PS") ? LILAC : GREEN;
            JLabel icon = text(tag, 15, accent);
            icon.setPreferredSize(new Dimension(34, 24));
            item.add(icon, BorderLayout.WEST);
            JPanel title = panel(new GridLayout(2, 1));
            title.add(text(station.toString(), 16, WHITE));
            title.add(text("PKR " + (int) station.calculateBill(60) + " / hour", 12, MUTED));
            item.add(title, BorderLayout.CENTER);
            JLabel status = text("Free", 14, GREEN);
            item.add(status, BorderLayout.EAST);
            item.getAccessibleContext().setAccessibleName(station.toString());
            item.addActionListener(e -> select(station));
            rows.add(item);
            statuses.add(status);
            list.add(item);
        }
        left.add(list, BorderLayout.CENTER);
        return left;
    }

    private void select(GamingStation station) {
        selected = station;
        details.removeAll();
        clock = null;
        total = null;
        Session session = hub.active(selected);
        JPanel heading = panel(new GridLayout(2, 1, 0, 3));
        heading.add(text(session == null ? "NEW BOOKING" : "SESSION IN PROGRESS", 12, LILAC));
        heading.add(row(text(selected.toString(), 25, WHITE),
                text("PKR " + (int) selected.calculateBill(60) + " / hour", 14, MUTED)));
        details.add(heading, BorderLayout.NORTH);
        if (session == null) bookingForm();
        else sessionView(session);
        refresh();
        details.revalidate();
        details.repaint();
    }

    private void bookingForm() {
        JPanel form = panel(new GridLayout(8, 1, 0, 4));
        form.add(text("Customer name", 14, MUTED));
        JTextField name = new JTextField();
        name.setFont(new Font("SansSerif", Font.PLAIN, 16));
        name.setBackground(BG);
        name.setForeground(WHITE);
        name.setCaretColor(WHITE);
        name.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT), new EmptyBorder(0, 10, 0, 10)));
        form.add(name);
        form.add(text("Duration", 14, MUTED));
        JPanel plans = panel(new GridLayout(1, 4, 6, 0));
        int[] minutes = {0, 30, 60, 120};
        String[] labels = {"Open", "30 min", "1 hour", "2 hours"};
        JButton[] options = new JButton[4];
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < options.length; i++) {
            JButton option = button(labels[i], i == 0 ? ACCENT : SOFT);
            option.setActionCommand(Integer.toString(minutes[i]));
            group.add(option);
            if (i == 0) group.setSelected(option.getModel(), true);
            option.addActionListener(e -> {
                group.setSelected(option.getModel(), true);
                for (JButton b : options) b.setBackground(b == option ? ACCENT : SOFT);
            });
            options[i] = option;
            plans.add(option);
        }
        form.add(plans);
        JCheckBox vip = check("VIP member   /   15% off the full bill");
        JCheckBox extra = check("Second controller   /   PKR " + Bill.CONTROLLER_FEE);
        form.add(vip);
        form.add(selected.supportsController() ? extra : text("PC bookings include one seat.", 13, MUTED));
        form.add(text("Billing uses actual play time, rounded up to the minute.", 13, MUTED));
        form.add(text("Timed sessions stay active until checkout.", 13, MUTED));
        details.add(form, BorderLayout.CENTER);
        JButton book = button("Start session", ACCENT);
        book.setPreferredSize(new Dimension(100, 46));
        book.addActionListener(e -> perform(() -> {
            Customer customer = new Customer(name.getText(), vip.isSelected());
            int plan = Integer.parseInt(group.getSelection().getActionCommand());
            if (plan == 0 && !extra.isSelected()) hub.bookStation(customer, selected);
            else hub.bookStation(customer, selected, plan, extra.isSelected(), LocalDateTime.now());
            select(selected);
        }));
        name.addActionListener(e -> book.doClick());
        details.add(book, BorderLayout.SOUTH);
    }

    private void sessionView(Session session) {
        JPanel body = panel(new GridLayout(7, 1, 0, 7));
        String member = session.getCustomer().isVip() ? "VIP  -15%" : "Standard";
        if (session.hasExtraController()) member += "   /   2 controllers";
        body.add(row(text(session.getCustomer().getName(), 17, WHITE), text(member, 13, LILAC)));
        clock = text("", 18, GOLD);
        body.add(clock);
        JPanel actions = panel(new GridLayout(1, 2, 8, 0));
        JButton extend = button("+30 minutes", SOFT);
        extend.setEnabled(session.getPlannedMinutes() > 0);
        extend.addActionListener(e -> perform(() -> {
            hub.extend(selected);
            refresh();
        }));
        actions.add(extend);
        JButton move = button("Move station", SOFT);
        move.addActionListener(e -> perform(this::move));
        actions.add(move);
        body.add(actions);
        body.add(row(text("Snacks and drinks", 15, WHITE), text(Bill.money(session.getSnackTotal()), 14, MUTED)));
        JPanel pair = null;
        for (Snack snack : Snack.values()) {
            if (snack.ordinal() % 2 == 0) {
                pair = panel(new GridLayout(1, 2, 8, 0));
                body.add(pair);
            }
            JButton add = button("+ " + snack + "  " + snack.getPrice() + "  (" + session.count(snack) + ")", SOFT);
            add.addActionListener(e -> perform(() -> {
                hub.changeSnack(selected, snack, 1);
                select(selected);
            }));
            pair.add(add);
        }
        total = text("", 18, GREEN);
        JButton remove = button("Remove item", SOFT);
        remove.setEnabled(session.getSnackTotal() > 0);
        remove.addActionListener(e -> perform(this::removeSnack));
        body.add(row(total, remove));
        details.add(body, BorderLayout.CENTER);
        JButton checkout = button("Review bill and check out", ACCENT);
        checkout.setPreferredSize(new Dimension(100, 46));
        checkout.addActionListener(e -> perform(this::checkout));
        details.add(checkout, BorderLayout.SOUTH);
    }

    private void move() throws IOException {
        List<GamingStation> free = new ArrayList<>();
        for (GamingStation station : hub.getStations()) {
            if (station.getClass() == selected.getClass() && hub.active(station) == null) free.add(station);
        }
        if (free.isEmpty()) throw new BookingException("No other station of this type is free.");
        GamingStation next = (GamingStation) JOptionPane.showInputDialog(this, "Choose a free station",
                "Move session", JOptionPane.PLAIN_MESSAGE, null, free.toArray(), free.get(0));
        if (next != null) {
            hub.move(selected, next);
            select(next);
        }
    }

    private void removeSnack() throws IOException {
        List<Snack> items = new ArrayList<>();
        for (Snack snack : Snack.values()) if (hub.active(selected).count(snack) > 0) items.add(snack);
        Snack item = (Snack) JOptionPane.showInputDialog(this, "Remove one serving",
                "Snacks and drinks", JOptionPane.PLAIN_MESSAGE, null, items.toArray(), items.get(0));
        if (item != null) {
            hub.changeSnack(selected, item, -1);
            select(selected);
        }
    }

    private void checkout() throws IOException {
        Session s = hub.active(selected);
        LocalDateTime now = LocalDateTime.now();
        String receipt = s.getCustomer().getName() + "   /   " + selected + "\n\n" + s.billAt(now);
        int answer = JOptionPane.showConfirmDialog(this, plain(receipt + "\n\nConfirm payment and free this station?"),
                "Review bill", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            hub.checkout(selected, now);
            select(selected);
        }
    }

    private void refresh() {
        LocalDateTime now = LocalDateTime.now();
        int free = 0;
        for (int i = 0; i < rows.size(); i++) {
            GamingStation station = hub.getStations().get(i);
            Session session = hub.active(station);
            if (session == null) free++;
            rows.get(i).setBackground(station == selected ? SELECTED : PANEL);
            statuses.get(i).setText(session == null ? "Available" : session.clock(now));
            statuses.get(i).setForeground(session == null ? GREEN : GOLD);
        }
        available.setText(free + " of " + rows.size() + " available");
        revenue.setText("Today   " + Bill.money(hub.revenueOn(LocalDate.now())) + "   ");
        if (clock != null) {
            Session s = hub.active(selected);
            clock.setText(s.clock(now) + "    /    " + s.timeLeft(now));
            total.setText(now.isBefore(s.getStart()) ? "Check system clock"
                    : "Due   " + Bill.money(s.billAt(now).getAmountDue()));
        }
    }

    private void showHistory() {
        String[] columns = {"Checkout", "Customer", "Station", "Minutes", "Paid (PKR)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Session s : hub.history()) {
            model.addRow(new Object[]{s.getEnd().format(format), s.getCustomer().getName(),
                    s.getStation(), s.minutesAt(s.getEnd()), Bill.money(s.getPaid()).substring(4)});
        }
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        javax.swing.table.DefaultTableCellRenderer cell = new javax.swing.table.DefaultTableCellRenderer();
        cell.putClientProperty("html.disable", true);
        table.setDefaultRenderer(Object.class, cell);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setPreferredWidth(155);
        table.setPreferredScrollableViewportSize(new Dimension(680, 270));
        JOptionPane.showMessageDialog(this, new JScrollPane(table), "Checkout history   /   " + revenue.getText(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private JTextArea plain(String message) {
        JTextArea text = new JTextArea(message);
        text.setEditable(false);
        text.setOpaque(false);
        text.setFont(new Font("SansSerif", Font.PLAIN, 15));
        return text;
    }

    private void message(String title, String body) {
        JOptionPane.showMessageDialog(this, plain(body), title, JOptionPane.PLAIN_MESSAGE);
    }

    private interface Action {
        void run() throws IOException;
    }

    private void perform(Action action) {
        try {
            action.run();
        } catch (BookingException | IOException ex) {
            message("GameHub", ex.getMessage());
        }
    }
}
