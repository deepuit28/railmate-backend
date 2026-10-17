
package railmate;

public class Main {

    public static void main(String[] args) throws Exception {

        String baseUrl = "https://api.railradar.in/v1";
        String apiKey = System.getenv("RAILWAY_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("RAILWAY_API_KEY not found.");
            return;
        }

        RailwayApiClient apiClient =
                new RailwayApiClient(baseUrl, apiKey);

        // Test 1: Existing train details endpoint
        System.out.println("\n========== TRAIN DETAILS ==========");
        System.out.println(apiClient.getTrainData(11058));

        // Test 2: Live train status endpoint
        System.out.println("\n========== LIVE TRAIN STATUS ==========");
        System.out.println(apiClient.getLiveTrainStatus(11058));
    }
}
