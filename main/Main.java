package main;

import model.Weather;
import service.FileService;
import service.WeatherService;
import ui.MainUI;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            List<Weather> list = FileService.loadWeather("data/weather_data.csv");

            WeatherService service = new WeatherService(list);

            new MainUI(service);
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}
