
package railmate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RailwayService {

    private final RailwayApiClient apiClient;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RailwayService(RailwayApiClient apiClient) {
        this.apiClient = apiClient;
        this.geminiService = new GeminiService();
    }

    // 1. Train details
    public void testTrain(int trainNumber) throws Exception {
        String json = apiClient.getTrainData(trainNumber);

        System.out.println("\n========== API RESPONSE ==========");
        System.out.println(json);
        System.out.println("==================================");
    }

    public String askAboutTrain(int trainNumber, String question)
            throws Exception {

        String json = apiClient.getTrainData(trainNumber);
        return askGemini(question, json);
    }

    // 2. Live status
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

    // 4. Coach position
    public String askCoachPosition(
            int trainNumber,
            String stationCode,
            String question
    ) throws Exception {

        String json = apiClient.getCoachPosition(
                trainNumber, stationCode
        );

        return askGemini(question, json);
    }

    // 5. Trains between two stations
    public String askTrainsBetweenStations(
            String fromStation,
            String toStation,
            String question
    ) throws Exception {

        System.out.println("\nResolving station names...");

        String fromCode = resolveStationCode(fromStation);
        String toCode = resolveStationCode(toStation);

        System.out.println("Origin: " + fromStation + " -> " + fromCode);
        System.out.println("Destination: " + toStation + " -> " + toCode);

        String json = apiClient.getTrainsBetweenStations(
                fromCode,
                toCode
        );

        return askGemini(question, json);
    }

    // 6. Resolve station name into verified station code
    private String resolveStationCode(String stationName)
            throws Exception {

        if (stationName == null || stationName.isBlank()) {
            throw new StationResolutionException(
                    "Please provide a valid station name."
            );
        }

        String searchName = stationName.trim();

        // Search RailRadar station database
        String response = apiClient.searchStations(searchName);

        JsonNode root = objectMapper.readTree(response);

        JsonNode data = root.path("data");

        if (!root.path("success").asBoolean(false)
                || !data.isArray()) {

            throw new StationResolutionException(
                    "Unable to find station information for "
                            + searchName + "."
            );
        }

        List<JsonNode> matches = new ArrayList<>();

        for (JsonNode station : data) {

            if (station.path("isActive").asBoolean(true)) {
                matches.add(station);
            }
        }

        if (matches.isEmpty()) {
            throw new StationResolutionException(
                    "No active railway station found for '"
                            + searchName + "'. Please check the station name."
            );
        }

        // First priority: exact station code
        List<JsonNode> exactCodeMatches = new ArrayList<>();

        for (JsonNode station : matches) {

            String code = station.path("code").asText("");

            if (code.equalsIgnoreCase(searchName)) {
                exactCodeMatches.add(station);
            }
        }

        if (exactCodeMatches.size() == 1) {
            return exactCodeMatches.get(0).path("code").asText();
        }

        if (exactCodeMatches.size() > 1) {
            throw createAmbiguityException(searchName, exactCodeMatches);
        }

        // Second priority: exact normalized station name
        String normalizedInput = normalizeStationName(searchName);

        List<JsonNode> exactNameMatches = new ArrayList<>();

        for (JsonNode station : matches) {

            String officialName = station.path("name").asText("");

            if (normalizeStationName(officialName)
                    .equals(normalizedInput)) {

                exactNameMatches.add(station);
            }
        }

        if (exactNameMatches.size() == 1) {
            return exactNameMatches.get(0).path("code").asText();
        }

        if (exactNameMatches.size() > 1) {
            throw createAmbiguityException(searchName, exactNameMatches);
        }

        // Third priority: accept only one unambiguous result
        if (matches.size() == 1) {
            return matches.get(0).path("code").asText();
        }

        // Multiple possible stations: ask user
        throw createAmbiguityException(searchName, matches);
    }

    // Normalize station names for comparison
    private String normalizeStationName(String name) {

        return name.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .replaceAll("\\b(junction|jn)\\b", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Create a useful clarification message
    private StationResolutionException createAmbiguityException(
            String searchName,
            List<JsonNode> matches
    ) {

        StringBuilder message = new StringBuilder();

        message.append("I found multiple possible stations for '")
                .append(searchName)
                .append("'. Please specify which station you mean:\n");

        int count = Math.min(matches.size(), 5);

        for (int i = 0; i < count; i++) {

            JsonNode station = matches.get(i);

            message.append("\n")
                    .append(i + 1)
                    .append(". ")
                    .append(station.path("name").asText())
                    .append(" (")
                    .append(station.path("code").asText())
                    .append(")");
        }

        return new StationResolutionException(message.toString());
    }

    // Shared Gemini response method
    private String askGemini(String question, String json)
            throws Exception {

        String answer = geminiService.answerQuestion(question, json);

        System.out.println("\n========== RAILMATE AI ANSWER ==========");
        System.out.println(answer);
        System.out.println("========================================");

        return answer;
    }

    // Specific exception for station resolution
    public static class StationResolutionException extends Exception {

        public StationResolutionException(String message) {
            super(message);
        }
    }
}
