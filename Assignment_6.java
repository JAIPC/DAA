import java.util.*;

class ReliefItem {
    int id;
    String name;
    int weight;
    int utility;
    boolean perishable;

    public ReliefItem(int id, String name, int weight, int utility, boolean perishable) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.utility = utility;
        this.perishable = perishable;
    }
}

public class Assignment_6 {

    // ----------------------------------------------------------
    // 1. Brute Force Method
    // ----------------------------------------------------------
    public static int knapsackBruteForce(List<ReliefItem> items, int W, int n) {
        if (n == 0 || W == 0) return 0;
        ReliefItem current = items.get(n - 1);
        if (current.weight > W)
            return knapsackBruteForce(items, W, n - 1);
        else
            return Math.max(
                current.utility + knapsackBruteForce(items, W - current.weight, n - 1),
                knapsackBruteForce(items, W, n - 1)
            );
    }

    // ----------------------------------------------------------
    // 2. Dynamic Programming (Optimal)
    // ----------------------------------------------------------
    public static int knapsackDP(List<ReliefItem> items, int W) {
        int n = items.size();
        int[][] dp = new int[n + 1][W + 1];

        for (int i = 0; i <= n; i++) {
            for (int w = 0; w <= W; w++) {
                if (i == 0 || w == 0)
                    dp[i][w] = 0;
                else if (items.get(i - 1).weight <= w)
                    dp[i][w] = Math.max(
                        items.get(i - 1).utility + dp[i - 1][w - items.get(i - 1).weight],
                        dp[i - 1][w]
                    );
                else
                    dp[i][w] = dp[i - 1][w];
            }
        }

        // Backtrack to find selected items
        int res = dp[n][W];
        int w = W;
        System.out.println("\nOptimal Set of Items (DP):");
        for (int i = n; i > 0 && res > 0; i--) {
            if (res != dp[i - 1][w]) {
                ReliefItem item = items.get(i - 1);
                System.out.println("✔ " + item.name);
                res -= item.utility;
                w -= item.weight;
            }
        }
        return dp[n][W];
    }

    // ----------------------------------------------------------
    // 3. Greedy Approximation (Heuristic with Perishability)
    // ----------------------------------------------------------
    public static double knapsackGreedy(List<ReliefItem> items, int W) {
        items.sort((a, b) -> {
            double ratioA = (double) a.utility / a.weight + (a.perishable ? 1.0 : 0);
            double ratioB = (double) b.utility / b.weight + (b.perishable ? 1.0 : 0);
            return Double.compare(ratioB, ratioA);
        });

        int curWeight = 0;
        double totalUtility = 0.0;
        System.out.println("\nSelected Items (Greedy Approximation):");
        for (ReliefItem item : items) {
            if (curWeight + item.weight <= W) {
                curWeight += item.weight;
                totalUtility += item.utility;
                System.out.println("✔ " + item.name);
            }
        }
        return totalUtility;
    }

    // ----------------------------------------------------------
    // 4. Multi-Truck Allocation
    // ----------------------------------------------------------
    public static void multiTruckAllocation(List<ReliefItem> items, int[] truckCapacities) {
        System.out.println("\nMulti-Truck Allocation:");
        int truckNo = 1;
        for (int capacity : truckCapacities) {
            System.out.println("\nTruck " + truckNo + " (Capacity: " + capacity + " kg)");
            int utility = knapsackDP(items, capacity);
            System.out.println("Total Utility for Truck " + truckNo + ": " + utility);
            truckNo++;
        }
    }

    // ----------------------------------------------------------
    // MAIN FUNCTION
    // ----------------------------------------------------------
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<ReliefItem> items = new ArrayList<>();

        // Define disaster relief items
        items.add(new ReliefItem(1, "Medical Kits", 10, 60, true));
        items.add(new ReliefItem(2, "Food Supplies", 20, 100, true));
        items.add(new ReliefItem(3, "Water Bottles", 30, 120, false));
        items.add(new ReliefItem(4, "Blankets", 25, 80, false));
        items.add(new ReliefItem(5, "Tents", 40, 150, false));
        items.add(new ReliefItem(6, "First Aid Kits", 8, 70, true));
        items.add(new ReliefItem(7, "Fuel Cans", 35, 130, false));
        items.add(new ReliefItem(8, "Batteries", 12, 90, false));
        items.add(new ReliefItem(9, "Clothes", 18, 60, false));
        items.add(new ReliefItem(10, "Flashlights", 5, 40, false));
        items.add(new ReliefItem(11, "Satellite Phone", 6, 110, false));
        items.add(new ReliefItem(12, "Dry Fruits", 10, 85, true));
        items.add(new ReliefItem(13, "Power Banks", 7, 75, false));
        items.add(new ReliefItem(14, "Oxygen Cylinders", 32, 200, false));
        items.add(new ReliefItem(15, "Instant Meals", 15, 95, true));

        System.out.print("Enter Truck Capacity (kg): ");
        int W = sc.nextInt();

        long startBF = System.nanoTime();
        int bruteResult = knapsackBruteForce(items, W, items.size());
        long endBF = System.nanoTime();
        double bruteTime = (endBF - startBF) / 1e6;
        System.out.println("\n--- Brute Force Approach ---");
        System.out.println("Max Utility: " + bruteResult);
        System.out.printf("Execution Time: %.3f ms%n", bruteTime);

        long startDP = System.nanoTime();
        int dpResult = knapsackDP(items, W);
        long endDP = System.nanoTime();
        double dpTime = (endDP - startDP) / 1e6;
        System.out.println("\n--- Dynamic Programming Approach ---");
        System.out.println("Max Utility (DP): " + dpResult);
        System.out.printf("Execution Time: %.3f ms%n", dpTime);

        long startGR = System.nanoTime();
        double greedyResult = knapsackGreedy(items, W);
        long endGR = System.nanoTime();
        double greedyTime = (endGR - startGR) / 1e6;
        System.out.println("\n--- Greedy Approximation Approach ---");
        System.out.println("Approx Utility (Greedy): " + greedyResult);
        System.out.printf("Execution Time: %.3f ms%n", greedyTime);

        int[] truckCapacities = { W, W + 20, W + 40 };
        multiTruckAllocation(items, truckCapacities);

        System.out.println("\nPerformance Comparison Summary:");
        System.out.printf("Brute Force Time: %.3f ms%n", bruteTime);
        System.out.printf("Dynamic Programming Time: %.3f ms%n", dpTime);
        System.out.printf("Greedy Approximation Time: %.3f ms%n", greedyTime);

        sc.close();
    }
}
