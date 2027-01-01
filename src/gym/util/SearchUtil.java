package gym.util;
import gym.model.Member;
import java.util.*;
import java.util.function.Function;
public class SearchUtil {
    /** Binary search for every exact match of key (sorts a copy first). */
    public static List<Member> binary(List<Member> source, String key, Function<Member, String> field) {
        List<Member> list = SortUtil.mergeSort(source,
                Comparator.comparing(field, String.CASE_INSENSITIVE_ORDER));
        int low = 0, high = list.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int c = field.apply(list.get(mid)).compareToIgnoreCase(key);
            if (c < 0) low = mid + 1;
            else if (c > 0) high = mid - 1;
            else {
                int from = mid, to = mid + 1;   // widen to include duplicates
                while (from > 0 && field.apply(list.get(from - 1)).equalsIgnoreCase(key)) from--;
                while (to < list.size() && field.apply(list.get(to)).equalsIgnoreCase(key)) to++;
                return new ArrayList<>(list.subList(from, to));
            }
        }
        return new ArrayList<>();
    }
    /** Linear search for partial matches. */
    public static List<Member> linear(List<Member> source, String key, Function<Member, String> field) {
        List<Member> found = new ArrayList<>();
        for (Member m : source)
            if (field.apply(m).toLowerCase().contains(key.toLowerCase())) found.add(m);
        return found;
    }
}
