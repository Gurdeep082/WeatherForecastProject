package model;
public class Weather {
    private String city;
    private double lat;
    private double lon;
    private int temperature;
    private int humidity;
    private int aqi;
    private int windSpeed;
    private String windDir;

    public Weather(String city, double lat, double lon, int temperature, int humidity, int aqi, int windSpeed, String windDir) {
        this.city = city;
        this.lat = lat;
        this.lon = lon;
        this.temperature = temperature;
        this.humidity = humidity;
        this.aqi = aqi;
        this.windSpeed = windSpeed;
        this.windDir = windDir;
    }

    public String getCity() { return city; }
    public double getLat() { return lat; }
    public double getLon() { return lon; }
    public int getTemperature() { return temperature; }
    public int getHumidity() { return humidity; }
    public int getAqi() { return aqi; }
    public int getWindSpeed() { return windSpeed; }
    public String getWindDir() { return windDir; }

    @Override
    public String toString() {
        return "City: " + city +
                "\nTemp: " + temperature + "°C" +
                "\nHumidity: " + humidity + "%" +
                "\nAQI: " + aqi +
                "\nWind: " + windSpeed + " km/h (" + windDir + ")";
    }
}
