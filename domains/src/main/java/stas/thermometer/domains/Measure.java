package stas.thermometer.domains;

import java.time.ZonedDateTime;

public record Measure (double Observed, String ThermometerName, String Type, ZonedDateTime Date) {
}
