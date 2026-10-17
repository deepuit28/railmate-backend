
package railmate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RailwayApiClient {

    private final HttpClient client;
    private final String baseUrl;
    private final String apiKey;

    public RailwayApiClient(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.client = HttpClient.newHttpClient();
    }

    // 1. Get train details and route information
    public String getTrainData(int trainNumber) throws Exception {
        String url = baseUrl + "/trains/" + trainNumber;
        return sendGetRequest(url);
    }

    // 2. Get live train status
    public String getLiveTrainStatus(int trainNumber) throws Exception {
        String url = baseUrl + "/trains/" + trainNumber + "/live";
        return sendGetRequest(url);
    }

    // 3. Get coach layout
    public String getCoachLayout(int trainNumber) throws Exception {
        String url = baseUrl + "/trains/" + trainNumber + "/coaches";
        return sendGetRequest(url);
    }

    // 4. Get coach position at a station
    public String getCoachPosition(
            int trainNumber,
            String stationCode
    ) throws Exception {
        String url = baseUrl + "/trains/" + trainNumber
                + "/coaches/" + stationCode;
        return sendGetRequest(url);
    }

    // 5. Get trains between two stations
    public String getTrainsBetweenStations(
            String fromStation,
            String toStation
    ) throws Exception {
        String url = baseUrl + "/trains/between/"
                + fromStation + "/" + toStation;
        return sendGetRequest(url);
    }

    // Shared method for making API requests
    private String sendGetRequest(String url) throws Exception {

        System.out.println("Calling API:");
        System.out.println(url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-API-Key", apiKey)
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RailwayApiException(
                    "API Error. HTTP Status: "
                            + response.statusCode()
                            + " | Response: "
                            + response.body()
            );
        }

        return response.body();
    }
}
