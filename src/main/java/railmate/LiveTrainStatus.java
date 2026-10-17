package railmate;

public class LiveTrainStatus {

    private Train train;
    private String status;
    private int delayMinutes;

    private StationsStatus currentStation;
    private StationsStatus nextStation;

    public LiveTrainStatus(
            Train train,
            String status,
            int delayMinutes,
            StationsStatus currentStation,
            StationsStatus nextStation) {

        this.train = train;
        this.status = status;
        this.delayMinutes = delayMinutes;
        this.currentStation = currentStation;
        this.nextStation = nextStation;
    }

    public Train getTrain() {
        return train;
    }

    public String getStatus() {
        return status;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }

    public StationsStatus getCurrentStation() {
        return currentStation;
    }

    public StationsStatus getNextStation() {
        return nextStation;
    }

    public void displayStatus() {

        System.out.println();
        System.out.println("========== RAILMATE ==========");

        System.out.println("Train Number : "
                + train.getTrainNumber());

        System.out.println("Train Name   : "
                + train.getTrainName());

        System.out.println("Route        : "
                + train.getSource()
                + " → "
                + train.getDestination());

        System.out.println("Status       : "
                + status);

        System.out.println("Delay        : "
                + delayMinutes
                + " minutes");

        if (currentStation != null) {
            System.out.println("Current      : "
                    + currentStation.getStationName()
                    + " ("
                    + currentStation.getStationCode()
                    + ")");
        }

        if (nextStation != null) {
            System.out.println("Next         : "
                    + nextStation.getStationName()
                    + " ("
                    + nextStation.getStationCode()
                    + ")");
        }

        System.out.println("===============================");
    }
}