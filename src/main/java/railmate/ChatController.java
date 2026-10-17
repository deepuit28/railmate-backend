
package railmate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final RailwayService railwayService;
    private final GeminiService geminiService;

    public ChatController(RailwayService railwayService) {
        this.railwayService = railwayService;
        this.geminiService = new GeminiService();
    }

    @GetMapping("/api/chat")
    public String chat(
            @RequestParam String question,
            @RequestParam(required = false) String history) {

        if (question == null || question.isBlank()) {
            return "What would you like to know about Indian Railways?";
        }

        try {
            String conversationHistory =
                    (history == null || history.isBlank())
                            ? "No previous conversation."
                            : history;

            // Step 1: Understand the latest message using conversation context.
            ChatIntent intent = geminiService.understandQuestion(
                    question,
                    conversationHistory
            );

            if (intent == null || intent.getIntent() == null) {
                return "I couldn't understand your request. Please try again.";
            }

            // Step 2: Route to the appropriate railway API.
            switch (intent.getIntent().trim().toUpperCase()) {

                case "LIVE_STATUS":
                    if (intent.getTrainNumber() == null) {
                        return "Which train number would you like the live status for?";
                    }

                    return railwayService.askLiveStatus(
                            intent.getTrainNumber(), question);

                case "TRAIN_DETAILS":
                    if (intent.getTrainNumber() == null) {
                        return "Which train number would you like details for?";
                    }

                    return railwayService.askAboutTrain(
                            intent.getTrainNumber(), question);

                case "COACH_LAYOUT":
                    if (intent.getTrainNumber() == null) {
                        return "Please provide the train number to see its coach layout.";
                    }

                    return railwayService.askCoachLayout(
                            intent.getTrainNumber(), question);

                case "COACH_POSITION":
                    if (intent.getStationCode() == null
                            || intent.getStationCode().isBlank()) {
                        if (intent.getStationName() != null
                                && !intent.getStationName().isBlank()) {
                            return "I identified the station as " + intent.getStationName()
                                    + ", but I need its verified station code to check the coach position.";
                        }

                        return "At which station do you want to check the coach position?";
                    }

                    return railwayService.askCoachPosition(
                            intent.getTrainNumber(),
                            intent.getStationCode(),
                            question
                    );

                case "TRAINS_BETWEEN_STATIONS":
                    if (intent.getFromStation() == null
                            || intent.getFromStation().isBlank()
                            || intent.getToStation() == null
                            || intent.getToStation().isBlank()) {
                        return "Please tell me both your starting station and destination.";
                    }

                    return railwayService.askTrainsBetweenStations(
                            intent.getFromStation(),
                            intent.getToStation(),
                            question);

                case "CLARIFICATION_NEEDED":
                    if (intent.getClarificationQuestion() != null
                            && !intent.getClarificationQuestion().isBlank()) {
                        return intent.getClarificationQuestion();
                    }

                    return "Could you clarify which train or stations you mean?";

                case "GENERAL_RAILWAY_QUESTION":
                    return "I can help with train status, delays, schedules, "
                            + "coach layouts, and trains between stations. "
                            + "What would you like to know?";

                default:
                    return "I couldn't identify the type of railway request. "
                            + "Please try rephrasing your question.";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "I couldn't process your request right now. Please try again.";
        }
    }
}
