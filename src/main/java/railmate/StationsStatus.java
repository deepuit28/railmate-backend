package railmate;

public class StationsStatus {

    private String stationName;
    private String stationCode;

    private String scheduledArrival;
    private String scheduledDeparture;

    private String actualArrival;
    private String actualDeparture;

    private int delayMinutes;

    public StationsStatus(
            String stationName,
            String stationCode,
            String scheduledArrival,
            String scheduledDeparture,
            String actualArrival,
            String actualDeparture,
            int delayMinutes) {

        this.stationName = stationName;
        this.stationCode = stationCode;
        this.scheduledArrival = scheduledArrival;
        this.scheduledDeparture = scheduledDeparture;
        this.actualArrival = actualArrival;
        this.actualDeparture = actualDeparture;
        this.delayMinutes = delayMinutes;
    }

    public String getStationName() {
        return stationName;
    }

    public String getStationCode() {
        return stationCode;
    }

    public String getScheduledArrival() {
        return scheduledArrival;
    }

    public String getScheduledDeparture() {
        return scheduledDeparture;
    }

    public String getActualArrival() {
        return actualArrival;
    }

    public String getActualDeparture() {
        return actualDeparture;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }
}