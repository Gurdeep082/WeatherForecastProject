package service;

import java.util.*;
import model.Weather;
import util.CustomException;
import util.DistanceCalculator;

public class WeatherService {
    private List<Weather> weatherList;

    public WeatherService(List<Weather> list) {
        this.weatherList = list;
    }

    public Weather searchCity(String name) throws CustomException {
        return weatherList.stream()
                .filter(w -> w.getCity().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new CustomException("City not found! Showing nearest available location."));
    }

    public Weather getNearest(double lat, double lon) {
        return weatherList.stream()
                .min(Comparator.comparingDouble(w ->
                        DistanceCalculator.distance(lat, lon, w.getLat(), w.getLon())
                ))
                .get();
    }

    // Return a copy of available weather entries as a simple fallback list
    public List<Weather> searchCityFallback() {
        return new ArrayList<>(weatherList);
    }
}
