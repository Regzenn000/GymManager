package gym.controller;
import gym.model.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
/** Validation and CRUD between the view and the model. */
public class MemberController {
    public final MemberRepository repo = new MemberRepository();

    public void start() throws IOException {
        repo.load();
        if (repo.planList.isEmpty()) {
            addPlan("Monthly", "1"); addPlan("Quarterly", "3"); addPlan("Yearly", "12");
        }
        if (repo.all.isEmpty()) {   // sample records for the first run
            String[] names = {"Aarav Sharma", "Sita Gurung", "Bikash Rai", "Nisha Thapa", "Rohan KC"};
            for (int i = 0; i < names.length; i++)
                save(0, names[i], "980000000" + i, repo.planList.get(i % 3),
                        LocalDate.now().minusDays(40 - i * 9).toString(), "" + (1500 + i * 500), "Sample");
        }
    }
    public void addPlan(String name, String months) throws IOException {
        String n = clean(name);
        if (n.isEmpty()) throw new IllegalArgumentException("Plan name is required.");
        if (repo.planList.stream().anyMatch(p -> p.name().equalsIgnoreCase(n)))
            throw new IllegalArgumentException("That plan already exists.");
        int m = Integer.parseInt(months.trim());
        if (m < 1 || m > 36) throw new IllegalArgumentException("Months must be 1 to 36.");
        repo.planList.add(new MembershipPlan(n, m));
        repo.save();
    }
    /** id 0 adds a new member; any other id updates that member. */
    public void save(int id, String name, String phone, MembershipPlan plan,
            String date, String fee, String notes) throws IOException {
        if (clean(name).isEmpty()) throw new IllegalArgumentException("Name is required.");
        if (!phone.matches("\\d{10}")) throw new IllegalArgumentException("Phone must be 10 digits.");
        if (repo.all.stream().anyMatch(m -> m.id() != id && m.phone().equals(phone)))
            throw new IllegalArgumentException("Phone number is already registered.");
        LocalDate join;
        try { join = LocalDate.parse(date.trim()); }
        catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Enter a real date as YYYY-MM-DD.");
        }
        if (join.getYear() < 2000 || join.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date must be between 2000-01-01 and today.");
        double amount = Double.parseDouble(fee.trim());
        if (!(amount >= 0) || Double.isInfinite(amount))
            throw new IllegalArgumentException("Fee must be zero or more.");
        int newId = id != 0 ? id : repo.all.stream().mapToInt(Member::id).max().orElse(0) + 1;
        Member member = new Member(newId, clean(name), phone, plan.name(), join,
                join.plusMonths(plan.months()), amount, clean(notes));
        if (id == 0) { repo.all.add(member); repo.remember(newId); }
        else repo.all.replaceAll(m -> m.id() == id ? member : m);
        repo.save();
    }
    public Member find(int id) {
        return repo.all.stream().filter(m -> m.id() == id).findFirst().orElse(null);
    }
    public void delete(int id) throws IOException {
        Member m = find(id);
        repo.all.remove(m);
        repo.deleted.push(m);
        repo.save();
    }
    public void undo() throws IOException {
        if (repo.deleted.isEmpty()) throw new IllegalArgumentException("Nothing to undo.");
        repo.all.add(repo.deleted.pop());
        repo.save();
    }
    /** Fees of members whose join date is within the last given days. */
    public double fees(int days) {
        LocalDate from = LocalDate.now().minusDays(days);
        return repo.all.stream().filter(m -> m.joinDate().isAfter(from)).mapToDouble(Member::fee).sum();
    }
    private static String clean(String s) { return s.replaceAll("[\\t\\r\\n]", " ").trim(); }
}
