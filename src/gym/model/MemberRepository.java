package gym.model;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
/** Holds the data and reads/writes the text files. */
public class MemberRepository {
    private final Path members = Path.of("members.tsv"), plans = Path.of("plans.tsv");
    public final List<Member> all = new ArrayList<>();
    public final List<MembershipPlan> planList = new ArrayList<>();
    public final Queue<Integer> recent = new LinkedList<>();   // FIFO: last 5 added
    public final Deque<Member> deleted = new ArrayDeque<>();   // used as a stack for undo

    public void remember(int id) {
        recent.offer(id);
        if (recent.size() > 5) recent.poll();
    }
    public void load() throws IOException {
        if (Files.exists(plans)) for (String line : Files.readAllLines(plans)) {
            String[] p = line.split("\t");
            planList.add(new MembershipPlan(p[0], Integer.parseInt(p[1])));
        }
        if (Files.exists(members)) for (String line : Files.readAllLines(members)) {
            String[] p = line.split("\t", -1);
            all.add(new Member(Integer.parseInt(p[0]), p[1], p[2], p[3],
                    LocalDate.parse(p[4]), LocalDate.parse(p[5]), Double.parseDouble(p[6]), p[7]));
        }
        all.stream().map(Member::id).sorted().forEach(this::remember);
    }
    public void save() throws IOException {
        Files.write(members, all.stream().map(m -> String.join("\t", "" + m.id(), m.name(), m.phone(),
                m.plan(), "" + m.joinDate(), "" + m.expiry(), "" + m.fee(), m.notes())).toList());
        Files.write(plans, planList.stream().map(p -> p.name() + "\t" + p.months()).toList());
    }
}
