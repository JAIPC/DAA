import java.util.*;

class Edge {
    int to;
    double weight;

    Edge(int to, double weight) {
        this.to = to;
        this.weight = weight;
    }
}

public class Assignment_4 {
    private static Map<Integer, List<Edge>> graph = new HashMap<>();

    // Dijkstra’s algorithm with path reconstruction
    public static double[] dijkstra(int source, int numNodes, int[] parent) {
        double[] dist = new double[numNodes];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1); // Track previous nodes
        dist[source] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));
        pq.add(new int[]{source, 0});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0];
            double d = curr[1];
            if (d > dist[u]) continue;

            for (Edge edge : graph.getOrDefault(u, new ArrayList<>())) {
                int v = edge.to;
                double weight = edge.weight;

                if (dist[u] + weight < dist[v]) {
                    dist[v] = dist[u] + weight;
                    parent[v] = u; // Store previous node
                    pq.add(new int[]{v, (int) dist[v]});
                }
            }
        }
        return dist;
    }

    // Function to update a road’s travel time (dynamic traffic)
    public static void updateEdgeWeight(int from, int to, double newWeight) {
        for (Edge edge : graph.getOrDefault(from, new ArrayList<>())) {
            if (edge.to == to) {
                edge.weight = newWeight;
                break;
            }
        }
    }

    // Helper method to reconstruct the shortest path
    public static List<Integer> reconstructPath(int source, int destination, int[] parent) {
        List<Integer> path = new ArrayList<>();
        for (int at = destination; at != -1; at = parent[at]) {
            path.add(at);
        }
        Collections.reverse(path);
        if (path.get(0) != source) return Collections.emptyList(); // No path found
        return path;
    }

    public static void main(String[] args) {
        int numNodes = 6;

        // Graph representation (intersection network)
        graph.put(0, new ArrayList<>(Arrays.asList(new Edge(1, 4), new Edge(2, 2))));
        graph.put(1, new ArrayList<>(Arrays.asList(new Edge(2, 5), new Edge(3, 10))));
        graph.put(2, new ArrayList<>(Arrays.asList(new Edge(4, 3))));
        graph.put(3, new ArrayList<>(Arrays.asList(new Edge(5, 11))));
        graph.put(4, new ArrayList<>(Arrays.asList(new Edge(3, 4))));
        graph.put(5, new ArrayList<>());

        int ambulance = 0;
        int hospital = 5;

        int[] parent = new int[numNodes];
        double[] dist = dijkstra(ambulance, numNodes, parent);

        // --- Initial result ---
        List<Integer> path = reconstructPath(ambulance, hospital, parent);
        System.out.println("Initial shortest time to hospital: " + dist[hospital] + " minutes");
        System.out.println("Optimal route: " + path);

        // --- Update due to changing traffic ---
        System.out.println("\nTraffic update: road 2->4 now slower (weight 10)");
        updateEdgeWeight(2, 4, 10);

        // Recalculate after update
        dist = dijkstra(ambulance, numNodes, parent);
        path = reconstructPath(ambulance, hospital, parent);

        System.out.println("\nUpdated shortest time to hospital: " + dist[hospital] + " minutes");
        System.out.println("Updated optimal route: " + path);
    }
}
