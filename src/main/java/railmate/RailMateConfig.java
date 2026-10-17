
package railmate;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RailMateConfig {

    @Bean
    public RailwayApiClient railwayApiClient() {

        String baseUrl = "https://api.railradar.in/v1";
        String apiKey = System.getenv("RAILWAY_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "RAILWAY_API_KEY environment variable not found."
            );
        }

        return new RailwayApiClient(baseUrl, apiKey);
    }

    @Bean
    public RailwayService railwayService(
            RailwayApiClient railwayApiClient
    ) {
        return new RailwayService(railwayApiClient);
    }
}
