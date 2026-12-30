package com.mintmachine.facio.work;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Assigns one unit from a pool of counted stacks to each requirement. Requirements with the fewest
 * candidates are filled first, and a small backtracking search covers the cases where a greedy pick
 * would starve a later, narrower requirement. Plain Java, so it can be unit tested without the game.
 */
public final class Matcher {
    private Matcher() {}

    /** One stack in the pool: a key the caller recognises and how many units it still has. */
    public record Slot<K>(K key, int count) {}

    /**
     * @return for each slot key, how many units to take; null if the requirements can't all be met.
     */
    public static <K, S> Map<K, Integer> assign(
            List<Predicate<S>> requirements, List<Slot<K>> pool, Function<K, S> view) {
        int n = requirements.size();
        int m = pool.size();
        boolean[][] fits = new boolean[n][m];
        Integer[] order = new Integer[n];
        int[] options = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
            for (int j = 0; j < m; j++) {
                fits[i][j] = pool.get(j).count() > 0
                        && requirements.get(i).test(view.apply(pool.get(j).key()));
                if (fits[i][j]) {
                    options[i]++;
                }
            }
            if (options[i] == 0) {
                return null;
            }
        }
        Arrays.sort(order, Comparator.comparingInt(i -> options[i]));
        int[] left = new int[m];
        for (int j = 0; j < m; j++) {
            left[j] = pool.get(j).count();
        }
        int[] chosen = new int[n];
        int[] budget = {20000};
        if (!search(0, order, fits, left, chosen, budget)) {
            return null;
        }
        Map<K, Integer> take = new IdentityHashMap<>();
        for (int k = 0; k < n; k++) {
            K key = pool.get(chosen[order[k]]).key();
            take.merge(key, 1, Integer::sum);
        }
        return take;
    }

    private static boolean search(int k, Integer[] order, boolean[][] fits, int[] left, int[] chosen, int[] budget) {
        if (k == order.length) {
            return true;
        }
        if (--budget[0] < 0) {
            return false;
        }
        int i = order[k];
        // prefer the slot with the most units left, so wide stacks absorb repeats first
        List<Integer> candidates = new ArrayList<>();
        for (int j = 0; j < left.length; j++) {
            if (fits[i][j] && left[j] > 0) {
                candidates.add(j);
            }
        }
        candidates.sort(Comparator.comparingInt(j -> -left[j]));
        for (int j : candidates) {
            left[j]--;
            chosen[i] = j;
            if (search(k + 1, order, fits, left, chosen, budget)) {
                return true;
            }
            left[j]++;
        }
        return false;
    }
}
