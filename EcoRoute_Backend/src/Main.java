import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * MAIN BACKEND CONTROLLER - EcoRoute Sofia
 * This class coordinates the Python data scraper, processes the air quality results,
 * and launches the local web server for the frontend visualization.
 */
public class Main {
    public static void main(String[] args) {
        // SYSTEM PATH CONFIGURATION
        // Using user.dir ensures the project works on any machine (GitHub ready)
        String projectPath = System.getProperty("user.dir") + File.separator;
        String pythonScript = projectPath + "fetch_data.py";
        String airQualityFile = projectPath + "air_quality.json";
        String adviceFile = projectPath + "advice.json";

        // PHASE 1: DATA ACQUISITION
        // Triggering the Python script to fetch live satellite data from OpenWeatherMap
        try {
            System.out.println("Step 1: Connecting to weather station...");
            Process p = Runtime.getRuntime().exec("python3 " + pythonScript);
            p.waitFor(); // Wait for the script to finish writing air_quality.json
            Thread.sleep(1500L); // Brief pause to ensure file system stability
            System.out.println("Data downloaded successfully.");
        } catch (Exception e) {
            System.out.println("Python Error: " + e.getMessage());
        }

        // PHASE 2: DATA ANALYSIS & PREPROCESSING (Dataset Analysis)
        // Reading the JSON output and determining the routing strategy (Eco vs Normal)
        try {
            System.out.println("Step 2: Analyzing air quality in Sofia...");
            File f = new File(airQualityFile);

            if (!f.exists()) {
                System.out.println("Critical Error: File NOT FOUND at " + airQualityFile);
            } else {
                // Reading raw bytes and converting to UTF-8 String
                String content = new String(Files.readAllBytes(Paths.get(airQualityFile)), StandardCharsets.UTF_8);

                // DATA PARSING: Extracting the AQI (Air Quality Index) value
                if (content.contains("\"aqi\"")) {
                    String aqiPart = content.split("\"aqi\"\\s*:\\s*")[1];
                    String aqiValue = aqiPart.split("[,}]")[0].trim();
                    int aqi = (int)Double.parseDouble(aqiValue);

                    // DECISION LOGIC: Determining health status and UI color codes
                    // Threshold is set to 40 for Eco-Mode activation
                    String status = aqi <= 40 ? "CLEAN AIR" : "POLLUTION DETECTED";
                    String advice = aqi <= 40 ? "Fresh air. Enjoy your run!" : "Dust detected. Activating Eco-Route!";
                    String color = aqi <= 40 ? "#2ecc71" : "#e74c3c";

                    System.out.println("------------------------------------");
                    System.out.println("CURRENT AQI IN SOFIA: " + aqi);
                    System.out.println("STATUS: " + status);
                    System.out.println("------------------------------------");

                    // GENERATING ADVICE.JSON: This file provides instructions to the JavaScript Frontend
                    String adviceJson = String.format(
                            "{\"status\": \"%s\", \"message\": \"%s\", \"color\": \"%s\", \"suggestEco\": %b}",
                            status, advice, color, aqi > 40
                    );

                    Files.write(Paths.get(adviceFile), adviceJson.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Exception e) {
            System.out.println("Analysis Error: " + e.getMessage());
        }

        // PHASE 3: SERVER DEPLOYMENT
        // Launching a local HTTP server and opening the browser for the user
        try {
            System.out.println("Step 3: Launching local server...");

            // macOS specific script to open a new terminal window and run the server
            String script = "tell application \"Terminal\" to do script \"cd '" + projectPath + "' && python3 -m http.server 8000\"";
            String[] cmd = new String[]{"osascript", "-e", script};
            Runtime.getRuntime().exec(cmd);

            Thread.sleep(2000L); // Wait for the server to bind to port 8000

            // Auto-open the default browser to the project URL
            Runtime.getRuntime().exec("open http://localhost:8000");
            System.out.println("Server active at http://localhost:8000");

        } catch (Exception var14) {
            System.out.println("Server Error: Port 8000 might be in use.");
        }
    }
}