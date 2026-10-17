package railmate;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

public class GeminiService {

    private final List<Client> clients;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final String model = "gemini-3.5-flash-lite";

    // Stores the cooldown expiry time for each quota-exhausted key.
    private final ConcurrentHashMap<Integer, Long> quotaCooldownUntil =
            new ConcurrentHashMap<>();

    // Skip quota-exhausted keys for five minutes.
    private static final long QUOTA_COOLDOWN_MS = 5 * 60 * 1000L;

    public GeminiService() {
        List<Client> configuredClients = new ArrayList<>();

        String[] variableNames = {
               "GOOGLE_API_KEY_7",
                "GOOGLE_API_KEY",
                "GOOGLE_API_KEY_2",
                "GOOGLE_API_KEY_3",
                "GOOGLE_API_KEY_4",
                "GOOGLE_API_KEY_5",
                "GOOGLE_API_KEY_6"
        };

        for (String variableName : variableNames) {
            String apiKey = System.getenv(variableName);

            if (apiKey != null && !apiKey.isBlank()) {
                configuredClients.add(
                        Client.builder().apiKey(apiKey).build()
                );
            }
        }

        if (configuredClients.isEmpty()) {
            throw new IllegalStateException(
                    "No Gemini API key found. Configure GOOGLE_API_KEY."
            );
        }

        this.clients = List.copyOf(configuredClients);
    }

    private GenerateContentResponse generateContent(String prompt)
            throws Exception {

        Exception lastException = null;
        int attempted = 0;

        for (int i = 0; i < clients.size(); i++) {

            // Check whether this key is temporarily unavailable.
            long now = System.currentTimeMillis();
            Long cooldownUntil = quotaCooldownUntil.get(i);

            if (cooldownUntil != null) {
                if (now < cooldownUntil) {
                    continue;
                }

                // Cooldown expired: allow this key to be tried again.
                quotaCooldownUntil.remove(i, cooldownUntil);
            }

            attempted++;

            try {
                return clients.get(i).models.generateContent(
                        model,
                        prompt,
                        null
                );

            } catch (Exception e) {
                lastException = e;

                String errorMessage = String.valueOf(e.getMessage())
                        .toUpperCase(Locale.ROOT);

                boolean quotaError =
                        errorMessage.contains("429")
                                || errorMessage.contains("RESOURCE_EXHAUSTED")
                                || errorMessage.contains("QUOTA");

                if (quotaError) {
                    // Remember this key's quota failure.
                    quotaCooldownUntil.put(
                            i,
                            System.currentTimeMillis()
                                    + QUOTA_COOLDOWN_MS
                    );

                    // Immediately try the next configured key.
                    continue;
                }

                // Preserve the existing behavior for other errors.
                throw e;
            }
        }

        if (attempted == 0) {
            throw new IllegalStateException(
                    "All Gemini keys are temporarily cooling down. "
                            + "Please try again shortly."
            );
        }

        throw new IllegalStateException(
                "ALL_GEMINI_KEYS_QUOTA_EXHAUSTED: "
                        + "All attempted Gemini API keys have reached "
                        + "their available quota. Please try again later.",
                lastException
        );
    }

    public String answerQuestion(
            String question,
            String railRadarJson
    ) throws Exception {

        String prompt = """
                You are RailMate AI, a friendly and reliable assistant for Indian Railways.

                Answer the user's question using the supplied RailRadar JSON response as your factual source.

                **Accuracy Rules**
                1. Do not invent train, station, timing, platform, delay, or distance information.
                2. If the data does not contain an answer, clearly say so.
                3. Distinguish scheduled times from actual or predicted times.
                4. Explain delays in minutes and distances in kilometres.
                5. Do not claim information is live unless the data supports that claim.
                6. Answer the user's specific question directly before adding extra details.
                7. Never present predictions as confirmed facts.
                8. Do not repeat irrelevant JSON data.

                **Formatting and Emoji Rules**
                9. Use relevant emojis naturally according to the user's question and the available railway data.
                10. Choose emojis dynamically based on context; do not use the same emoji for every response.
                11. Use 🚆 for train details, 🕒 for timings, ⏳ for delays, 🚉 for stations and platforms, 📍 for locations and distances, 🛤️ for routes, and 🚃 for coach information when relevant.
                12. Use 👋 for greetings and ⚠️ for important warnings or unavailable information when appropriate.
                13. Start with a short, clear heading when it improves readability.
                14. Use bold text for important train numbers, station names, arrival times, and delays.
                15. Prefer 3–6 concise bullet points for railway information. Use a short paragraph for simple questions.
                16. Avoid excessive emojis, repeated symbols, and unnecessary decorative formatting.
                17. Do not force emojis into every sentence. Keep the answer natural and easy to read.
                18. Never use emojis or formatting to imply certainty that the supplied data does not support.

                **Response Goal**
                Make every answer clear, readable, conversational, and relevant to the user's exact question while keeping all railway facts grounded in the supplied JSON data.

                User's question:
                %s

                RailRadar JSON data:
                %s
                """.formatted(
                question,
                railRadarJson
        );


        long start = System.currentTimeMillis();

        GenerateContentResponse response = generateContent(prompt);

        System.out.println(
                "Gemini answer time: "
                        + (System.currentTimeMillis() - start)
                        + " ms"
        );


        String answer = response.text();

        if (answer == null || answer.isBlank()) {
            throw new IllegalStateException(
                    "Gemini returned an empty response."
            );
        }

        return answer;
    }

    public ChatIntent understandQuestion(
            String question,
            String conversationHistory
    ) throws Exception {

        String prompt = """
                You are the intent-understanding engine for RailMate AI,
                an Indian Railways assistant.

                Analyze the latest user message and conversation history.
                Return ONLY one valid JSON object without Markdown.

                Allowed intent values:
                LIVE_STATUS
                TRAIN_DETAILS
                COACH_LAYOUT
                COACH_POSITION
                TRAINS_BETWEEN_STATIONS
                GENERAL_RAILWAY_QUESTION
                CLARIFICATION_NEEDED

                JSON format:
                {
                   "intent": "COACH_POSITION",
                   "trainNumber": 11058,
                   "fromStation": null,
                   "toStation": null,
                   "stationCode": null,
                   "stationName": "Bhopal",
                   "clarificationQuestion": null
                }

                Rules:
                1. Understand natural language and spelling mistakes.
                2. Current location, delays, running status, or next station
                   means LIVE_STATUS.
                3. Timetable, train name, origin, destination, or scheduled
                   route questions mean TRAIN_DETAILS.
                4. Coach or bogie layout means COACH_LAYOUT.
                5. Coach position at a station means COACH_POSITION.
                6. Finding trains between stations means
                   TRAINS_BETWEEN_STATIONS.
                7. Reuse train numbers and station references from the
                   conversation history when clearly applicable.
                8. Never invent train numbers or station codes.
                9. Put user-provided station names in fromStation and
                   toStation. Do not invent station codes.
                10. If essential information is missing, use
                    CLARIFICATION_NEEDED.
                11. If the user sends only a five-digit train number,
                    use LIVE_STATUS.
                12. Use a number or null for trainNumber.
                13. Use null for unknown fields.

                Conversation history:
                %s

                Latest user message:
                %s
                """.formatted(
                conversationHistory == null
                        ? "No previous conversation."
                        : conversationHistory,
                question
        );


        long start = System.currentTimeMillis();

        GenerateContentResponse response = generateContent(prompt);

        System.out.println(
                "Gemini intent time: "
                        + (System.currentTimeMillis() - start)
                        + " ms"
        );


        String json = response.text();

        if (json == null || json.isBlank()) {
            throw new IllegalStateException(
                    "Gemini returned an empty intent response."
            );
        }

        json = json.trim()
                .replaceAll("^```json\\s*", "")
                .replaceAll("^```\\s*", "")
                .replaceAll("\\s*```$", "");

        ChatIntent intent = objectMapper.readValue(
                json,
                ChatIntent.class
        );

        if (intent == null
                || intent.getIntent() == null
                || intent.getIntent().isBlank()) {
            throw new IllegalStateException(
                    "Gemini did not return a valid intent."
            );
        }

        return intent;
    }
}
