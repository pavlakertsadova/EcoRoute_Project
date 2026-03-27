import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.io.File;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        // Използваме директния път, който вече знаем, че работи при Вас
        String projectPath = "/Users/pavlaivanova/Desktop/EcoRoute_Project/";

        String pythonScript = projectPath + "fetch_data.py";
        String airQualityFile = projectPath + "air_quality.json";
        String adviceFile = projectPath + "advice.json";

        // 1. СТАРТИРАНЕ НА PYTHON
        try {
            System.out.println("🔄 Свързване с метеорологичната станция...");
            Process p = Runtime.getRuntime().exec("python3 " + pythonScript);
            p.waitFor();
            Thread.sleep(1500);
            System.out.println("✅ Данните са изтеглени.");
        } catch (Exception e) {
            System.out.println("❌ Грешка при Python: " + e.getMessage());
        }

        // 2. АНАЛИЗ (Кодът Ви тук е перфектен)
        try {
            System.out.println("🚀 Анализ на софийския въздух...");
            File f = new File(airQualityFile);
            if (!f.exists()) {
                System.out.println("⚠️ Файлът НЕ Е НАМЕРЕН в: " + airQualityFile);
            } else {
                String content = new String(Files.readAllBytes(Paths.get(airQualityFile)), StandardCharsets.UTF_8);
                if (content.contains("\"aqi\"")) {
                    String aqiPart = content.split("\"aqi\"\\s*:\\s*")[1];
                    String aqiValue = aqiPart.split("[,}]")[0].trim();
                    int aqi = (int) Double.parseDouble(aqiValue);

                    String status = (aqi <= 40) ? "🟢 ЧИСТ ВЪЗДУХ" : "⚠️ ЗАМЪРСЯВАНЕ";
                    String advice = (aqi <= 40) ? "Въздухът е свеж. Приятно бягане!" : "Въздухът е запрашен. Използваме еко маршрут!";
                    String color = (aqi <= 40) ? "#2ecc71" : "#e74c3c";

                    System.out.println("------------------------------------");
                    System.out.println("📊 ТЕКУЩ AQI В СОФИЯ: " + aqi);
                    System.out.println("📢 СТАТУС: " + status);
                    System.out.println("------------------------------------");

                    String adviceJson = String.format(
                            "{\"status\": \"%s\", \"message\": \"%s\", \"color\": \"%s\", \"suggestEco\": %b}",
                            status, advice, color, (aqi > 40)
                    );
                    Files.write(Paths.get(adviceFile), adviceJson.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Грешка при анализа: " + e.getMessage());
        }

        // 3. СЪРВЪР
        try {
            System.out.println("🌐 Стартиране на сървъра...");
            String script = "tell application \"Terminal\" to do script \"cd '" + projectPath + "' && python3 -m http.server 8000\"";
            String[] cmd = {"osascript", "-e", script};
            Runtime.getRuntime().exec(cmd);
            Thread.sleep(2000);
            Runtime.getRuntime().exec("open http://localhost:8000");
        } catch (Exception e) {
            System.out.println("⚠️ Сървърна грешка.");
        }
    }
}