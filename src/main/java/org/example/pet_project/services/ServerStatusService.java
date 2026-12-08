package org.example.pet_project.services;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Locale;

@Service
public class ServerStatusService {

    private static final Path STATUS_FILE =
            Path.of("/opt/server-status/server-status.json");
    private static final Locale RU = Locale.forLanguageTag("ru-RU");

    public String render() {
        try {
            var json = new JSONObject(Files.readString(STATUS_FILE));
            var updatedAt = Instant.parse(json.getString("updatedAt"));
            if (updatedAt.isBefore(Instant.now().minus(Duration.ofMinutes(3)))) {
                return "Статистика сервера не обновлялась больше трёх минут.";
            }
            var uptime = Duration.ofSeconds(json.getLong("uptimeSeconds"));
            String drive = json.getString("diskDrive");
            if (!drive.matches("[A-Za-z]:")) {
                return "В статистике сервера некорректно указан диск.";
            }
            return String.format(RU, """
                    Статистика сервера
                    UP time: %d д. %d ч. %d мин.
                    RAM занято: %.1f / %.1f ГБ
                    Диск %s свободно: %.0f / %.0f ГБ
                    """,
                    uptime.toDays(), uptime.toHoursPart(), uptime.toMinutesPart(),
                    json.getLong("ramUsedBytes") / 1_073_741_824.0,
                    json.getLong("ramTotalBytes") / 1_073_741_824.0,
                    drive,
                    json.getLong("diskFreeBytes") / 1_000_000_000.0,
                    json.getLong("diskSizeBytes") / 1_000_000_000.0);
        } catch (IOException | JSONException | DateTimeParseException e) {
            return "Не удалось прочитать статистику сервера.";
        }
    }
}