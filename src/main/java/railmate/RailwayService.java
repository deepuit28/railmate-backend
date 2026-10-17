
package railmate;

public class RailwayService {

    private final RailwayApiClient apiClient;
    private final GeminiService geminiService;

    public RailwayService(RailwayApiClient apiClient) {
        this.apiClient = apiClient;
        this.geminiService = new GeminiService();
    }

    // Existing method: print raw train details
    public void testTrain(int trainNumber) throws Exception {
        String json = apiClient.getTrainData(trainNumber);

        System.out.println("\n========== API RESPONSE ==========");
        System.out.println(json);
        System.out.println("==================================");
    }

    // 1. Train details and route
    public String askAboutTrain(int trainNumber, String question)
            throws Exception {
        String json = apiClient.getTrainData(trainNumber);
        return askGemini(question, json);
    }

    // 2. Live running status
    public String askLiveStatus(int trainNumber, String question)
            throws Exception {
        String json = apiClient.getLiveTrainStatus(trainNumber);
        return askGemini(question, json);
    }

    // 3. Coach layout
    public String askCoachLayout(int trainNumber, String question)
            throws Exception {
        String json = apiClient.getCoachLayout(trainNumber);
        return askGemini(question, json);
    }

    // 4. Coach position at a station
    public String askCoachPosition(
            int trainNumber,
            String stationCode,
            String question
    ) throws Exception {
        String json = apiClient.getCoachPosition(trainNumber, stationCode);
        return askGemini(question, json);
    }

    // 5. Trains between two stations

    public String askTrainsBetweenStations(
            String fromStation,
            String toStation,
            String question
    ) throws Exception {

        fromStation = normalizeStationCode(fromStation);
        toStation = normalizeStationCode(toStation);

        String json = apiClient.getTrainsBetweenStations(
                fromStation, toStation
        );

        return askGemini(question, json);
    }

    private String normalizeStationCode(String station) {
        if (station == null) {
            return null;
        }

        String normalized = station.trim()
                .toUpperCase(java.util.Locale.ROOT);

        switch (normalized) {
            case "BHOPAL":
            case "BHOPAL JUNCTION":
                return "BPL";

            case "BINA":
            case "BINA JUNCTION":
            case "BINA JN":
                return "BINA";

            case "GANJ BASODA":
                return "BAQ";

            default:
                return normalized;
        }
    }


    // Shared method: send API data and question to Gemini
    private String askGemini(String question, String json)
            throws Exception {

        String answer = geminiService.answerQuestion(question, json);

        System.out.println("\n========== RAILMATE AI ANSWER ==========");
        System.out.println(answer);
        System.out.println("========================================");

        return answer;
    }
}
