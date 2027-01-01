package gym.util;
import java.util.*;
public class SortUtil {
    /** Stable merge sort, O(n log n). Returns a new list. */
    public static <T> List<T> mergeSort(List<T> list, Comparator<T> order) {
        if (list.size() < 2) return new ArrayList<>(list);
        int mid = list.size() / 2;
        List<T> a = mergeSort(list.subList(0, mid), order);
        List<T> b = mergeSort(list.subList(mid, list.size()), order);
        List<T> out = new ArrayList<>(list.size());
        int i = 0, j = 0;
        while (i < a.size() && j < b.size())
            out.add(order.compare(a.get(i), b.get(j)) <= 0 ? a.get(i++) : b.get(j++));
        out.addAll(a.subList(i, a.size()));
        out.addAll(b.subList(j, b.size()));
        return out;
    }
}
