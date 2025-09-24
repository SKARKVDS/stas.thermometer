package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.domains.Alert;

public class AlertTest {
    @Test
    public void testConstructor() {
        new Alert(0.0f);
    }

    @Test
    public void should_be_correctly_initialised() {
        Alert alert = new Alert(0.0f);
        assert(alert.Expected()==0.0f);
    }
}
