import java.util.*;

class Route {
    String to;
    double cost;

    Route(String to, double cost) {
        this.to = to;
        this.cost = cost;
    }
}

public class Assignment_5 {
    static Map<String, List<Route>> graph = new HashMap<>();
    static Map<String, Double> minCost = new HashMap<>();
    static Map<String, String> nextCity = new HashMap<>();
    static List<List<String>> stages = new ArrayList<>();

    // ----------------------------------------------------------
    // Compute minimum delivery cost using Dynamic Programming
    // ----------------------------------------------------------
    public static void computeMinCost(String destination) {
        minCost.put(destination, 0.0);

        // Go backward from last stage to first stage
        for (int stage = stages.size() - 2; stage >= 0; stage--) {
            for (String city : stages.get(stage)) {
                double min = Double.MAX_VALUE;
                String bestNext = null;

                for (Route route : graph.getOrDefault(city, new ArrayList<>())) {
                    double c = route.cost + minCost.getOrDefault(route.to, Double.MAX_VALUE);
                    if (c < min) {
                        min = c;
                        bestNext = route.to;
                    }
                }

                if (bestNext != null) {
                    minCost.put(city, min);
                    nextCity.put(city, bestNext);
                    System.out.printf("Stage %d: %-10s -> %-10s | Route Cost: %.2f | Total Min Cost: %.2f%n",
                            stage + 1, city, bestNext, getRouteCost(city, bestNext), min);
                }
            }
        }
    }

    // ----------------------------------------------------------
    // Helper: Get route cost between two cities
    // ----------------------------------------------------------
    public static double getRouteCost(String from, String to) {
        for (Route route : graph.getOrDefault(from, new ArrayList<>())) {
            if (route.to.equals(to)) return route.cost;
        }
        return 0;
    }

    // ----------------------------------------------------------
    // Helper: Reconstruct optimal route
    // ----------------------------------------------------------
    public static List<String> reconstructPath(String source, String destination) {
        List<String> path = new ArrayList<>();
        String current = source;
        while (!current.equals(destination)) {
            path.add(current);
            current = nextCity.get(current);
        }
        path.add(destination);
        return path;
    }

    // ----------------------------------------------------------
    // MAIN: Entry point
    // ----------------------------------------------------------
    public static void main(String[] args) {

        // Define stages (source → hubs → warehouses → destination)
        stages.add(Arrays.asList("Pune"));                         // Stage 1: Source
        stages.add(Arrays.asList("Nashik", "Aurangabad"));         // Stage 2: Transit Hubs
        stages.add(Arrays.asList("Nagpur", "Amravati"));           // Stage 3: Warehouses
        stages.add(Arrays.asList("Raipur"));                       // Stage 4: Destination

        // Build directed graph (routes with costs)
        graph.put("Pune", Arrays.asList(new Route("Nashik", 2), new Route("Aurangabad", 3)));
        graph.put("Nashik", Arrays.asList(new Route("Nagpur", 3), new Route("Amravati", 2)));
        graph.put("Aurangabad", Arrays.asList(new Route("Nagpur", 2), new Route("Amravati", 4)));
        graph.put("Nagpur", Arrays.asList(new Route("Raipur", 2)));
        graph.put("Amravati", Arrays.asList(new Route("Raipur", 3)));

        String source = "Pune";
        String destination = "Raipur";

        System.out.println("\nSwiftCargo - Optimal Delivery Route Finder\n");
        computeMinCost(destination);

        // Reconstruct and display final route
        List<String> optimalPath = reconstructPath(source, destination);
        System.out.println("\nOptimal Delivery Path (Stage-wise):");
        for (int i = 0; i < optimalPath.size() - 1; i++) {
            String from = optimalPath.get(i);
            String to = optimalPath.get(i + 1);
            double cost = getRouteCost(from, to);
            System.out.printf("Stage %d: %-10s -> %-10s | Cost: %.2f%n", i + 1, from, to, cost);
        }

        System.out.printf("\nTotal Minimum Delivery Cost/Time: %.2f units\n", minCost.get(source));
    }
}
