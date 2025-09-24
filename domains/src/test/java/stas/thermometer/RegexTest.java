package stas.thermometer;

import org.junit.jupiter.api.Test;

import static stas.thermometer.domains.constants.Regex.*;

public class RegexTest {

    @Test
    public void should_recognize_temperature_jalon() {
        String line = "t0=20.0";
        assert(TEMPERATURE_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_temperature_jalon_with_space() {
        String line = "t 0=20.0";
        assert(!TEMPERATURE_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_recognize_temperature_jalon_with_letter() {
        String line = "t0=20.0a";
        assert(TEMPERATURE_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_temperature_jalon_with_wrong_start_letter() {
        String line = "d0=20.0";
        assert(!TEMPERATURE_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_recognize_humidity_jalon() {
        String line = "h0=0.5";
        assert(HUMIDITY_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_humidity_jalon_with_space() {
        String line = "h 0=0.4";
        assert(!HUMIDITY_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_recognize_humidity_jalon_with_letter() {
        String line = "h0=0.6";
        assert(HUMIDITY_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_humidity_jalon_with_wrong_start_letter() {
        String line = "d0=05";
        assert(!HUMIDITY_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_humidity_jalon_with_wrong_value() {
        String line = "h0=20.0";
        assert(!HUMIDITY_JALON_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_recognize_format() {
        String line = "f.temperature=0°";
        assert(FORMAT_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_format_with_space() {
        String line = "f .temperature=0°";
        assert(!FORMAT_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_recognize_db_config() {
        String line = "db.url=jdbc:postgresql://localhost:5432/thermometer";
        assert(DB_CONFIG_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_db_config_with_space() {
        String line = "db .url=jdbc:postgresql://localhost:5432/thermometer";
        assert(!DB_CONFIG_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_recognize_thermometer_name() {
        String line = "room=bedroom";
        assert(THERMOMETER_NAME_PATTERN.matcher(line).matches());
    }

    @Test
    public void should_not_recognize_thermometer_name_with_space() {
        String line = "room =bedroom";
        assert(!THERMOMETER_NAME_PATTERN.matcher(line).matches());
    }

}
