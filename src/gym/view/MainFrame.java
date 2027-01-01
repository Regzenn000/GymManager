package gym.view;
import gym.controller.MemberController;
import gym.model.*;
import gym.util.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private final MemberController controller;
    private final JLabel home = new JLabel("", SwingConstants.CENTER), stats = new JLabel();
    private final DefaultTableModel rows = model(), recentRows = model();
    private final JTable table = new JTable(rows);
    private final JTextField query = new JTextField(14);
    private final JComboBox<String> by = new JComboBox<>(new String[]{"Name", "Notes", "Date"}),
            match = new JComboBox<>(new String[]{"Partial", "Exact"}),
            sortBy = new JComboBox<>(new String[]{"Fee", "Join date"}),
            order = new JComboBox<>(new String[]{"Ascending", "Descending"});
    private List<Member> shown;

    public MainFrame(MemberController controller) {
        super("Gym Membership and Renewal Management System");
        this.controller = controller;
        JPanel dashboard = new JPanel(new BorderLayout(8, 8));
        dashboard.add(stats, BorderLayout.NORTH);
        dashboard.add(new JScrollPane(new JTable(recentRows)));

        JPanel tools = new JPanel(new GridLayout(2, 1));
        tools.add(bar(query, by, match, button("Search", this::search), button("Reset", this::refresh)));
        tools.add(bar(sortBy, order, button("Sort", this::sort)));
        JPanel list = new JPanel(new BorderLayout());
        list.add(tools, BorderLayout.NORTH);
        list.add(new JScrollPane(table));
        list.add(bar(button("Add", () -> form(0)), button("Edit", () -> form(selected())),
                button("View details", this::details), button("Delete", this::delete),
                button("Undo delete", () -> { controller.undo(); refresh(); }),
                button("Add plan", this::addPlan)), BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Home", home);
        tabs.add("Dashboard", dashboard);
        tabs.add("Members", list);
        add(tabs);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        refresh();
    }
    private interface Action { void run() throws Exception; }

    /** All button errors are handled here. */
    private JButton button(String text, Action action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            try { action.run(); }
            catch (NumberFormatException ex) { error("Enter numbers only for fee and months."); }
            catch (IOException ex) { error("File error: " + ex.getMessage()); }
            catch (IllegalArgumentException ex) { error(ex.getMessage()); }
            catch (Exception ex) { error("Unexpected error: " + ex); }
        });
        return b;
    }
    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    private static JPanel bar(JComponent... parts) {
        JPanel p = new JPanel();
        for (JComponent c : parts) p.add(c);
        return p;
    }
    private static DefaultTableModel model() {
        return new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Plan", "Join date",
                "Expiry", "Fee", "Notes", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
    private void fill(List<Member> list) {
        shown = list;
        rows.setRowCount(0);
        list.forEach(m -> rows.addRow(m.toRow()));
    }
    private void refresh() {
        List<Member> all = controller.repo.all;
        fill(new ArrayList<>(all));
        long expired = all.stream().filter(m -> m.status().equals("Expired")).count();
        long soon = all.stream().filter(m -> m.status().equals("Expiring soon")).count();
        String summary = "Total: " + all.size() + " | Active: " + (all.size() - expired)
                + " | Expiring soon: " + soon + " | Expired: " + expired
                + "<br>Fees, last 7 days: Rs. " + controller.fees(7)
                + " | last 30 days: Rs. " + controller.fees(30);
        home.setText("<html><center><h1>Welcome to Gym Manager</h1>" + summary + "</center></html>");
        stats.setText("<html>" + summary + "<h3>Recently added</h3></html>");
        recentRows.setRowCount(0);
        for (int id : controller.repo.recent) {
            Member m = controller.find(id);
            if (m != null) recentRows.addRow(m.toRow());
        }
    }
    private void search() {
        String key = query.getText().trim();
        if (key.isEmpty()) throw new IllegalArgumentException("Type something to search for.");
        Function<Member, String> field = switch (by.getSelectedIndex()) {
            case 0 -> Member::name;
            case 1 -> Member::notes;
            default -> m -> m.joinDate().toString();
        };
        fill(match.getSelectedIndex() == 0 ? SearchUtil.linear(controller.repo.all, key, field)
                : SearchUtil.binary(controller.repo.all, key, field));
        if (shown.isEmpty()) JOptionPane.showMessageDialog(this, "No matching members.");
    }
    private void sort() {
        Comparator<Member> c = sortBy.getSelectedIndex() == 0
                ? Comparator.comparingDouble(Member::fee) : Comparator.comparing(Member::joinDate);
        fill(SortUtil.mergeSort(shown, order.getSelectedIndex() == 0 ? c : c.reversed()));
    }
    private int selected() {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a member first.");
        return (int) table.getValueAt(row, 0);
    }
    private void details() {
        Member m = controller.find(selected());
        JOptionPane.showMessageDialog(this, "Name: " + m.name() + "\nPhone: " + m.phone()
                + "\nPlan: " + m.plan() + "\nJoined: " + m.joinDate() + "\nExpires: " + m.expiry()
                + "\nFee: Rs. " + m.fee() + "\nNotes: " + m.notes() + "\nStatus: " + m.status());
    }
    private void delete() throws IOException {
        int id = selected();
        if (JOptionPane.showConfirmDialog(this, "Delete this member?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            controller.delete(id);
            refresh();
        }
    }
    private void addPlan() throws IOException {
        JTextField name = new JTextField(), months = new JTextField();
        if (JOptionPane.showConfirmDialog(this, new Object[]{"Plan name", name, "Months", months},
                "Add plan", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION)
            controller.addPlan(name.getText(), months.getText());
    }
    private void form(int id) throws IOException {
        Member m = id == 0 ? null : controller.find(id);
        JTextField name = new JTextField(m == null ? "" : m.name()),
                phone = new JTextField(m == null ? "" : m.phone()),
                date = new JTextField((m == null ? LocalDate.now() : m.joinDate()).toString()),
                fee = new JTextField(m == null ? "" : "" + m.fee()),
                notes = new JTextField(m == null ? "" : m.notes());
        JComboBox<MembershipPlan> plan = new JComboBox<>(
                controller.repo.planList.toArray(new MembershipPlan[0]));
        for (MembershipPlan p : controller.repo.planList)
            if (m != null && p.name().equals(m.plan())) plan.setSelectedItem(p);
        Object[] fields = {"Full name", name, "Phone", phone, "Plan", plan,
                "Join date (YYYY-MM-DD)", date, "Fee (Rs.)", fee, "Notes", notes};
        while (JOptionPane.showConfirmDialog(this, fields, id == 0 ? "Add member" : "Edit member",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                controller.save(id, name.getText(), phone.getText().trim(),
                        (MembershipPlan) plan.getSelectedItem(), date.getText(), fee.getText(), notes.getText());
                refresh();
                return;   // keeps typed values if validation fails
            } catch (NumberFormatException e) { error("Fee must be a number, e.g. 1500."); }
              catch (IllegalArgumentException e) { error(e.getMessage()); }
        }
    }
}
