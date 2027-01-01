package gym.model;
import java.time.LocalDate;
/** One gym member. */
public record Member(int id, String name, String phone, String plan,
        LocalDate joinDate, LocalDate expiry, double fee, String notes) {
    public String status() {
        LocalDate today = LocalDate.now();
        if (expiry.isBefore(today)) return "Expired";
        return expiry.isBefore(today.plusDays(8)) ? "Expiring soon" : "Active";
    }
    public Object[] toRow() {
        return new Object[]{id, name, phone, plan, joinDate, expiry, fee, notes, status()};
    }
}
