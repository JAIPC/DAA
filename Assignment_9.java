import java.util.*;

public class Assignment_9 {

    static class SwiftShipTSP {

        private int numCities;
        private String[] cityNames;
        private int[][] distanceMatrix;
        private int[][] fuelCostMatrix;
        private int maxDeliveryTime;

        private int minTotalCost = Integer.MAX_VALUE;
        private List<Integer> optimalRoute;

        public SwiftShipTSP(String[] cityNames, int[][] distanceMatrix, int[][] fuelCostMatrix, int maxDeliveryTime) {
            this.numCities = cityNames.length;
            this.cityNames = cityNames;
            this.distanceMatrix = distanceMatrix;
            this.fuelCostMatrix = fuelCostMatrix;
            this.maxDeliveryTime = maxDeliveryTime;
            this.optimalRoute = new ArrayList<>();
        }

        // ---------- Calculate Lower Bound (Least Cost Estimation) ----------
        private int calculateLowerBound(boolean[] visited, int currentCity) {
            int bound = 0;

            for (int city = 0; city < numCities; city++) {
                if (!visited[city]) {
                    int minEdge = Integer.MAX_VALUE;
                    for (int next = 0; next < numCities; next++) {
                        if (city != next && !visited[next]) {
                            minEdge = Math.min(minEdge, fuelCostMatrix[city][next]);
                        }
                    }
                    bound += (minEdge == Integer.MAX_VALUE) ? 0 : minEdge;
                }
            }

            int minReturn = Integer.MAX_VALUE;
            for (int city = 0; city < numCities; city++) {
                if (!visited[city]) minReturn = Math.min(minReturn, fuelCostMatrix[city][0]);
            }
            if (minReturn != Integer.MAX_VALUE) bound += minReturn;

            return bound;
        }

        // ---------- Recursive Branch and Bound Search ----------
        private void branchAndBound(List<Integer> currentRoute, boolean[] visited, int currentCity, int currentCost) {

            if (currentRoute.size() == numCities) {
                int totalCost = currentCost + fuelCostMatrix[currentCity][0];
                int totalTime = calculateTotalTime(currentRoute) + distanceMatrix[currentCity][0];

                if (totalCost < minTotalCost && totalTime <= maxDeliveryTime) {
                    minTotalCost = totalCost;
                    optimalRoute = new ArrayList<>(currentRoute);
                    optimalRoute.add(0); // Return to starting city
                }
                return;
            }

            for (int nextCity = 0; nextCity < numCities; nextCity++) {
                if (!visited[nextCity]) {
                    int nextCost = currentCost + fuelCostMatrix[currentCity][nextCity];
                    int lowerBound = nextCost + calculateLowerBound(visited, nextCity);

                    if (lowerBound < minTotalCost) {
                        visited[nextCity] = true;
                        currentRoute.add(nextCity);

                        branchAndBound(currentRoute, visited, nextCity, nextCost);

                        visited[nextCity] = false;
                        currentRoute.remove(currentRoute.size() - 1);
                    }
                }
            }
        }

        // ---------- Calculate Total Delivery Time ----------
        private int calculateTotalTime(List<Integer> route) {
            int totalTime = 0;
            for (int i = 0; i < route.size() - 1; i++) {
                totalTime += distanceMatrix[route.get(i)][route.get(i + 1)];
            }
            if (!route.isEmpty()) totalTime += distanceMatrix[route.get(route.size() - 1)][0]; // return to start
            return totalTime;
        }

        // ---------- Helper: Convert Route to City Names ----------
        private String getRouteAsString(List<Integer> route) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < route.size(); i++) {
                sb.append(cityNames[route.get(i)]);
                if (i < route.size() - 1) sb.append(" -> ");
            }
            return sb.toString();
        }

        // ---------- Main Function to Run the Optimization ----------
        public void findOptimalRoute() {
            long startTime = System.currentTimeMillis();

            boolean[] visited = new boolean[numCities];
            List<Integer> currentRoute = new ArrayList<>();
            visited[0] = true; // Start from city 0
            currentRoute.add(0);

            branchAndBound(currentRoute, visited, 0, 0);

            long endTime = System.currentTimeMillis();

            System.out.println("\n================ SwiftShip Delivery Route Optimization ================");
            System.out.println("Cities: " + Arrays.toString(cityNames));
            System.out.println("Max Delivery Time: " + maxDeliveryTime + " units");
            System.out.println("---------------------------------------------------------------------");
            System.out.println("Optimal Delivery Route: " + getRouteAsString(optimalRoute));
            System.out.println("Minimum Total Fuel Cost: " + minTotalCost);
            System.out.println("Estimated Total Delivery Time: " + calculateTotalTime(optimalRoute));
            System.out.println("Computation Time: " + (endTime - startTime) + " ms");
            System.out.println("=====================================================================");
        }
    }

    // ------------------- MAIN METHOD -------------------
    public static void main(String[] args) {

        // Define cities
        String[] cities = {"Pune", "Mumbai", "Nagpur", "Nashik"};

        // Distance Matrix (in km or proxy time units)
        int[][] distanceMatrix = {
                {0, 10, 15, 20},
                {10, 0, 35, 25},
                {15, 35, 0, 30},
                {20, 25, 30, 0}
        };

        // Fuel Cost Matrix (represents fuel or road difficulty)
        int[][] fuelCostMatrix = {
                {0, 5, 8, 7},
                {5, 0, 12, 10},
                {8, 12, 0, 6},
                {7, 10, 6, 0}
        };

        int maxDeliveryTime = 100; // maximum allowed delivery time

        SwiftShipTSP optimizer = new SwiftShipTSP(cities, distanceMatrix, fuelCostMatrix, maxDeliveryTime);
        optimizer.findOptimalRoute();
    }
}
