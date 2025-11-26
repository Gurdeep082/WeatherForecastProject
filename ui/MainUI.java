package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalTime;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.Weather;
import service.WeatherService;
import util.CustomException;

/**
 * Modern full-window weather UI using rounded panels and gradients.
 * Uses WeatherService to fetch data from CSV and display it in cards.
 */
public class MainUI extends JFrame {
    private WeatherService service;
    private JTextField searchBar;
    private JLabel cityLabel;
    private JLabel tempLabel;
    private JTextArea messageArea;
    private JPanel centerCard;
    private JPanel forecastRow;
    private JPanel statsRow;
    private BufferedImage backgroundImg;
    private JPanel iconPanel;
    private model.Weather currentWeather;

    // change this to point to the uploaded reference image (or null if not using)
    private static final String REF_IMAGE_PATH = "/mnt/data/weather-app-ui-ux-screens-for-smart-watches-flat-design-illustrations-vector-2223508036.jpg";

    public MainUI(WeatherService service) {
        this.service = service;
        setTitle("Weather Forecast App");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        loadBackgroundImage();

        // top bar
        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);

        // center content
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.BOTH;

        // main card
        centerCard = createMainCard();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.7; gbc.weighty = 1.0;
        content.add(centerCard, gbc);

        // right-side panel for next-day / small stats
        JPanel rightPanel = createRightPanel();
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.3; gbc.weighty = 1.0;
        content.add(rightPanel, gbc);

        add(content, BorderLayout.CENTER);

        // bottom small info
        JPanel bottom = createBottomBar();
        add(bottom, BorderLayout.SOUTH);

        // load default: current location approximate (we simulate with city nearest to center)
        loadDefaultWeather();

        setVisible(true);
    }

    private void loadBackgroundImage() {
        try {
            File f = new File(REF_IMAGE_PATH);
            if (f.exists()) backgroundImg = ImageIO.read(f);
        } catch (Exception e) {
            backgroundImg = null;
        }
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout(10,10)) {
            @Override
            protected void paintComponent(Graphics g) {
                if (backgroundImg != null) {
                    Graphics2D g2 = (Graphics2D) g;
                    // draw faint background image with low opacity
                    Composite old = g2.getComposite();
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
                    g2.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), null);
                    g2.setComposite(old);
                }
                super.paintComponent(g);
            }
        };
        top.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        top.setOpaque(false);

        // search area (rounded, modern)
        JPanel searchWrap = new RoundedPanel(Color.WHITE, 20);
        searchWrap.setLayout(new BorderLayout(8,8));
        searchWrap.setPreferredSize(new Dimension(520, 48));

        // left magnifier icon (simple unicode glyph)
        JLabel mag = new JLabel(new String(Character.toChars(0x1F50D)));
        mag.setBorder(BorderFactory.createEmptyBorder(6,12,6,6));
        // prefer an emoji-capable font; fall back if not available on the system
        Font emojiFont = new Font("Segoe UI Emoji", Font.PLAIN, 18);
        if (emojiFont.canDisplay(0x1F50D)) {
            mag.setFont(emojiFont);
        } else {
            mag.setFont(new Font("SansSerif", Font.PLAIN, 18));
        }
        mag.setOpaque(false);

        searchBar = new JTextField();
        String placeholder = "Search city (e.g. Chandigarh)";
        searchBar.setText(placeholder);
        searchBar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchBar.setForeground(new Color(120,125,130));
        searchBar.setOpaque(false);
        searchBar.setBorder(BorderFactory.createEmptyBorder(8,6,8,6));
        searchBar.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchBar.getText().equals(placeholder)) {
                    searchBar.setText("");
                    searchBar.setForeground(new Color(30,35,40));
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchBar.getText().trim().isEmpty()) {
                    searchBar.setText(placeholder);
                    searchBar.setForeground(new Color(120,125,130));
                }
            }
        });

        RoundedButton searchBtn = new RoundedButton("Search", 18);
        searchBtn.setFocusable(false);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBackground(new Color(30,140,255));
        searchBtn.setBorder(BorderFactory.createEmptyBorder(8,14,8,14));
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchBtn.addActionListener(e -> searchWeather());

        searchWrap.add(mag, BorderLayout.WEST);
        searchWrap.add(searchBar, BorderLayout.CENTER);
        // add search and edit buttons grouped on the right
        RoundedButton editCsvButton = new RoundedButton("Edit CSV", 18);
        editCsvButton.setFocusable(false);
        editCsvButton.setForeground(Color.WHITE);
        editCsvButton.setBackground(new Color(30, 140, 255));
        editCsvButton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        editCsvButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        editCsvButton.addActionListener(ev -> openCsvEditor());

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        rightButtons.setOpaque(false);
        rightButtons.add(editCsvButton);
        rightButtons.add(searchBtn);

        searchWrap.add(rightButtons, BorderLayout.EAST);
        top.add(searchWrap, BorderLayout.WEST);

        // clock / placeholder
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        cityLabel = new JLabel("Welcome");
        cityLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        right.add(cityLabel);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JPanel createMainCard() {
        RoundedPanel panel = new RoundedPanel(new Color(245, 250, 255), 28);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));

        // header area with sun icon and big temp
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        // left icon and temp
        JPanel left = new JPanel(null);
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(320, 260));

        // Temp label
        tempLabel = new JLabel("—°C", SwingConstants.CENTER);
        tempLabel.setFont(new Font("Segoe UI", Font.BOLD, 72));
        tempLabel.setForeground(new Color(30,35,40));

        // custom icon drawing panel (will draw based on weather + time)
        iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int size = 90;
                int x = 18;
                int y = 8;
                boolean isDay = isDaytime();
                if (currentWeather != null) {
                    // simple heuristic: if humidity high, show cloud; otherwise sun/moon
                    if (currentWeather.getHumidity() >= 70) {
                        WeatherIcon.drawCloud(g2, x, y, size, size);
                    } else {
                        if (isDay) WeatherIcon.drawSun(g2, x, y, size);
                        else WeatherIcon.drawMoon(g2, x, y, size);
                    }
                } else {
                    // default preview
                    if (isDay) WeatherIcon.drawSun(g2, x, y, size);
                    else WeatherIcon.drawMoon(g2, x, y, size);
                }
                g2.dispose();
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setBounds(16, 10, 140, 120);

        tempLabel.setBounds(160, 14, 260, 120);
        left.add(iconPanel);
        left.add(tempLabel);

        header.add(left, BorderLayout.CENTER);


        panel.add(header, BorderLayout.NORTH);

        // forecast row (hourly cards)
        forecastRow = new JPanel();
        forecastRow.setOpaque(false);
        forecastRow.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        forecastRow.setPreferredSize(new Dimension(100,140));

        // make forecast row stretch to available width (responsive)
        // replace the FlowLayout preference with a single-row GridLayout so cards expand in full-screen
        forecastRow.setLayout(new GridLayout(1, 0, 12, 12));
        // allow the row to grow horizontally when the window is maximized
        forecastRow.setPreferredSize(new Dimension(0, 140));
        forecastRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        // initial hourly preview with time labels (e.g. "2 PM")
        for (int i = 0; i < 4; i++) {
            JPanel small = new RoundedPanel(Color.WHITE, 16);
            small.setPreferredSize(new Dimension(120, 100));
            small.setLayout(new BorderLayout());

            int hour = (LocalTime.now().getHour() + i) % 24;
            String timeText;
            if (hour == 0) timeText = "12 AM";
            else if (hour < 12) timeText = hour + " AM";
            else if (hour == 12) timeText = "12 PM";
            else timeText = (hour - 12) + " PM";

            JLabel timeLabel = new JLabel(timeText, SwingConstants.CENTER);
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            timeLabel.setForeground(new Color(100,110,120));
            small.add(timeLabel, BorderLayout.NORTH);

            JLabel t = new JLabel("—°C", SwingConstants.CENTER);
            t.setFont(new Font("Segoe UI", Font.BOLD, 18));
            small.add(t, BorderLayout.CENTER);

            forecastRow.add(small);
        }
        

        // add some placeholder cards (will be evenly sized by GridLayout)
        for (int i = 0; i < 4; i++) {
            JPanel small = new RoundedPanel(Color.WHITE, 16);
            small.setPreferredSize(new Dimension(120, 100));
            small.setLayout(new BorderLayout());
            JLabel t = new JLabel("34°C", SwingConstants.CENTER);
            t.setFont(new Font("Segoe UI", Font.BOLD, 18));
            small.add(t, BorderLayout.CENTER);
            forecastRow.add(small);
        }

        panel.add(forecastRow, BorderLayout.CENTER);

        // stats row
        statsRow = new JPanel(new GridLayout(1, 3, 12, 12));
        statsRow.setOpaque(false);
        statsRow.add(new SmallStatPanel("Humidity", "48%"));
        statsRow.add(new SmallStatPanel("Wind", "8 km/h"));
        statsRow.add(new SmallStatPanel("Precipitation", "20%"));

        panel.add(statsRow, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRightPanel() {
        RoundedPanel right = new RoundedPanel(new Color(255,255,255), 26);
        right.setLayout(new BorderLayout());
        right.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        right.setPreferredSize(new Dimension(300, 420));

        // big next-day banner
        JPanel banner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0,0, new Color(80,170,255), 0, h, new Color(130,200,255));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 20, 20);
                g2.setColor(new Color(255,255,255,200));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                g2.drawString("Tomorrow", 18, 32);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 34));
                g2.drawString("28° / 29°", 18, 70);
                // little sun icon
                WeatherIcon.drawSun(g2, w - 110, 18, 60);
            }
        };
        banner.setPreferredSize(new Dimension(260, 140));
        banner.setOpaque(false);
        right.add(banner, BorderLayout.NORTH);

        // small list: this week
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(12, 6, 12, 6));

        // populate next 7 days starting from tomorrow
        for (int i = 1; i <= 4; i++) {
            java.time.LocalDate day = java.time.LocalDate.now().plusDays(i);
            String dayName = day.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault());

            // random temps between 20 and 30 °C
            int t1 = java.util.concurrent.ThreadLocalRandom.current().nextInt(20, 31);
            int t2 = java.util.concurrent.ThreadLocalRandom.current().nextInt(20, 31);
            int low = Math.min(t1, t2);
            int high = Math.max(t1, t2);
            String temp = low + "° / " + high + "°";

            list.add(createWeekLine(dayName, temp));
        }

        right.add(list, BorderLayout.CENTER);

        return right;
    }

    private JPanel createWeekLine(String day, String temp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(260, 40));
        JLabel l1 = new JLabel(day);
        l1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel l2 = new JLabel(temp, SwingConstants.RIGHT);
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(l1, BorderLayout.WEST);
        p.add(l2, BorderLayout.EAST);
        return p;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        messageArea = new JTextArea("Status: Ready");
        messageArea.setRows(1);
        messageArea.setColumns(80);
        messageArea.setEditable(false);
        messageArea.setOpaque(false);
        bottom.add(messageArea);
        return bottom;
    }

    private void loadDefaultWeather() {
        // spawn a background thread to simulate loading
        new Thread(() -> {
            try {
                // try to pick a reasonable default (Chandigarh if available)
                Weather w = null;
                try {
                    w = service.searchCity("Chandigarh");
                } catch (CustomException e) {
                    List<Weather> list = service.searchCityFallback();
                    if (list != null && !list.isEmpty()) w = list.get(0);
                }
                if (w == null) {
                    w = service.getNearest(30.7333, 76.7794); // fallback coords
                }
                showWeather(w);
            } catch (Exception ex) {
                setMessage("Unable to load default weather: " + ex.getMessage());
            }
        }).start();
    }

    private void searchWeather() {
        String city = searchBar.getText().trim();
        if (city.isEmpty()) {
            setMessage("Please enter a city name.");
            return;
        }
        setMessage("Searching: " + city);
        new Thread(() -> {
            try {
                Weather w = service.searchCity(city);
                showWeather(w);
                setMessage("Loaded weather for " + w.getCity());
            } catch (CustomException ex) {
                // show nearest
                Weather near = service.getNearest(30.0, 76.0); // example coordinates
                showWeather(near);
                setMessage(ex.getMessage() + " Showing nearest: " + near.getCity());
            } catch (Exception e) {
                setMessage("Error: " + e.getMessage());
            }
        }).start();
    }

    private void showWeather(Weather w) {
        SwingUtilities.invokeLater(() -> {
            currentWeather = w;
            cityLabel.setText(w.getCity());
            tempLabel.setText(w.getTemperature() + "°C");
            // update forecast cards and stats
            updateStats(w);
            if (iconPanel != null) iconPanel.repaint();
        });
    }

    private boolean isDaytime() {
        int hour = LocalTime.now().getHour();
        return hour >= 6 && hour < 18;
    }

    private void updateStats(Weather w) {
        statsRow.removeAll();
        statsRow.add(new SmallStatPanel("Humidity", w.getHumidity() + "%"));
        statsRow.add(new SmallStatPanel("Wind", w.getWindSpeed() + " km/h"));
        statsRow.add(new SmallStatPanel("AQI", String.valueOf(w.getAqi())));
        statsRow.revalidate();
        statsRow.repaint();

        // update forecastRow placeholders (simple example)
        forecastRow.removeAll();
        for (int i = 0; i < 4; i++) {
            JPanel small = new RoundedPanel(Color.WHITE, 16);
            small.setPreferredSize(new Dimension(120, 100));
            small.setLayout(new BorderLayout());

            int hour = (LocalTime.now().getHour() + i) % 24;
            String timeText;
            if (hour == 0) timeText = "12 AM";
            else if (hour < 12) timeText = hour + " AM";
            else if (hour == 12) timeText = "12 PM";
            else timeText = (hour - 12) + " PM";

            JLabel timeLabel = new JLabel(timeText, SwingConstants.CENTER);
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            timeLabel.setForeground(new Color(100,110,120));
            small.add(timeLabel, BorderLayout.NORTH);

            int tempVal = w.getTemperature() + i; // simple illustrative delta
            JLabel t = new JLabel(tempVal + "°C", SwingConstants.CENTER);
            t.setFont(new Font("Segoe UI", Font.BOLD, 18));
            small.add(t, BorderLayout.CENTER);

            forecastRow.add(small);
        }
        forecastRow.revalidate();
        forecastRow.repaint();
    }

    private void setMessage(String msg) {
        SwingUtilities.invokeLater(() -> messageArea.setText(msg));
    }

    // method to open CSV editor / chooser (single proper definition)
    private void openCsvEditor() {
        // Path provided: edit this CSV directly
        String path = "C:\\Users\\saini\\Downloads\\WeatherForecastProject\\data\\weather_data.csv";
        File fileToEdit = new File(path);

        try {
            if (!fileToEdit.exists()) {
                // ensure parent dirs exist
                File parent = fileToEdit.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                boolean created = fileToEdit.createNewFile();
                if (created) setMessage("Created new CSV: " + fileToEdit.getAbsolutePath());
                else setMessage("CSV did not exist and could not be created: " + fileToEdit.getAbsolutePath());
            }

            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                try {
                    if (desktop.isSupported(Desktop.Action.EDIT)) {
                        desktop.edit(fileToEdit);
                    } else {
                        // fallback to open if no edit action available
                        desktop.open(fileToEdit);
                    }
                    setMessage("Opened CSV: " + fileToEdit.getAbsolutePath());
                } catch (Exception ex) {
                    setMessage("Failed to open CSV: " + ex.getMessage());
                }
            } else {
                setMessage("Desktop actions not supported. CSV path: " + fileToEdit.getAbsolutePath());
            }
        } catch (Exception e) {
            setMessage("Error accessing CSV: " + e.getMessage());
        }
    }
}