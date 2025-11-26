package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import model.Weather;

public class FileService {
    public static List<Weather> loadWeather(String filePath) throws Exception {
        List<Weather> list = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        String line;
        // Read first line and detect header. If it's not a header, parse it as data.
        String first = br.readLine();
        if (first == null) {
            br.close();
            return list;
        }

        String lower = first.toLowerCase();
        if (!lower.contains("city") && !lower.contains("latitude")) {
            // first line looks like data, parse it
            String[] data = first.split(",");
            if (data.length >= 8) {
                Weather w = new Weather(
                    data[0].trim(),
                    Double.parseDouble(data[1].trim()),
                    Double.parseDouble(data[2].trim()),
                    Integer.parseInt(data[3].trim()),
                    Integer.parseInt(data[4].trim()),
                    Integer.parseInt(data[5].trim()),
                    Integer.parseInt(data[6].trim()),
                    data[7].trim()
                );
                list.add(w);
            }
        }

        while((line = br.readLine()) != null) {
            String[] data = line.split(",");
            if (data.length < 8) continue;
            Weather w = new Weather(
                data[0].trim(),
                Double.parseDouble(data[1].trim()),
                Double.parseDouble(data[2].trim()),
                Integer.parseInt(data[3].trim()),
                Integer.parseInt(data[4].trim()),
                Integer.parseInt(data[5].trim()),
                Integer.parseInt(data[6].trim()),
                data[7].trim()
            );
            list.add(w);
        }
        br.close();
        return list;
    }
}
