package gym.model;
/** Membership category and its length. */
public record MembershipPlan(String name, int months) {
    @Override public String toString() { return name; }
}
