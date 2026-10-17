package railmate;

import java.util.ArrayList;

public class RailwayRoute {

    private ArrayList<StationsStatus> stations;

    public RailwayRoute() {
        stations = new ArrayList<>();
    }

    public void addStation(StationsStatus station) {
        stations.add(station);
    }

    public ArrayList<StationsStatus> getStations() {
        return stations;
    }
}