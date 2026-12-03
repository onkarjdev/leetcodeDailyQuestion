import java.util.*;

class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        // Give each ungrouped item (-1) its own unique group ID.
        int nextGroupId = m;
        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = nextGroupId++;
            }
        }
        int totalGroups = nextGroupId;

        List<List<Integer>> itemGraph = new ArrayList<>(n);
        int[] itemInDegree = new int[n];
        for (int i = 0; i < n; i++) {
            itemGraph.add(new ArrayList<>());
        }

        List<List<Integer>> groupGraph = new ArrayList<>(totalGroups);
        int[] groupInDegree = new int[totalGroups];
        for (int g = 0; g < totalGroups; g++) {
            groupGraph.add(new ArrayList<>());
        }

        // Build item and group dependency graphs.
        // beforeItems.get(v) contains items u that must come before v.
        for (int v = 0; v < n; v++) {
            int gv = group[v];
            for (int u : beforeItems.get(v)) {
                itemGraph.get(u).add(v);
                itemInDegree[v]++;

                int gu = group[u];
                if (gu != gv) {
                    groupGraph.get(gu).add(gv);
                    groupInDegree[gv]++;
                }
            }
        }

        List<Integer> sortedItems = topoSort(itemGraph, itemInDegree, n);
        if (sortedItems.size() < n) {
            return new int[0];
        }

        List<Integer> sortedGroups = topoSort(groupGraph, groupInDegree, totalGroups);
        if (sortedGroups.size() < totalGroups) {
            return new int[0];
        }

        // Bucket items by group while preserving their relative topological order.
        Map<Integer, List<Integer>> groupedItems = new HashMap<>();
        for (int item : sortedItems) {
            groupedItems.computeIfAbsent(group[item], k -> new ArrayList<>()).add(item);
        }

        int[] result = new int[n];
        int idx = 0;
        for (int g : sortedGroups) {
            List<Integer> itemsInGroup = groupedItems.get(g);
            if (itemsInGroup != null) {
                for (int item : itemsInGroup) {
                    result[idx++] = item;
                }
            }
        }

        return result;
    }

    private List<Integer> topoSort(List<List<Integer>> graph, int[] inDegree, int count) {
        Queue<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < count; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
            }
        }

        List<Integer> order = new ArrayList<>(count);
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            order.add(curr);
            for (int next : graph.get(curr)) {
                if (--inDegree[next] == 0) {
                    queue.offer(next);
                }
            }
        }

        return order;
    }
}