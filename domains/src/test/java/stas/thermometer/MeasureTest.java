package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.domains.Measure;

import java.time.ZonedDateTime;

public class MeasureTest {

    @Test
    public void should_be_correctly_initialised() {
        // Arrange
        ZonedDateTime date = ZonedDateTime.now();
        Measure measure = new Measure(20, "Living room 1", "temperature", date);

        // Assert
        assert(measure.Observed() == 20);
        assert(measure.ThermometerName().equals("Living room 1"));
        assert(measure.Type().equals("temperature"));
        assert(measure.Date() == date);
    }

}
