package stas.thermometer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import stas.thermometer.domains.Thermometer;
import stas.thermometer.domains.interfaces.FormatInterface;

import java.util.HashMap;
import java.util.Map;


public class ThermometerTest {
    private Map<Integer,Float> jalons;
    private Thermometer thermometer;

    @BeforeEach
    void setup() {
        thermometer = new Thermometer("Thermomètre de la cuisine",new HashMap<>(),new HashMap<>(),new HashMap<>());
        thermometer.addFormat("temperature", "00,00°");
        thermometer.addTemperatureJalon(0, 20.5f);
        thermometer.addTemperatureJalon(1, 19.5f);
        thermometer.addHumidityJalon(0, 0.5f);
        thermometer.addHumidityJalon(1, 0.5f);
        jalons = Map.of(0, 20.5f, 1, 19.5f);
    }

    @Test
    void can_get_name() {
        assert(thermometer.Name().equals("Thermomètre de la cuisine"));
    }

    @Test
    void can_add_format() {
        thermometer.addFormat("humidity", "0%");
        Map<String, FormatInterface> formats = thermometer.Formats();
        assert(formats.size()==2);
    }

    @Test
    void can_get_format() {
        FormatInterface temperatureFormat = thermometer.getFormat("temperature");
        assert(temperatureFormat!=null);
    }
    @Test
    void temperature_should_be_between() {
        float temperatureGenerated = thermometer.getMeasureToReach(jalons);
        assert(temperatureGenerated>=18 && temperatureGenerated<=22);
    }

    @Test
    void can_get_temperature_jalons() {
        assert(thermometer.getTemperatureJalons().equals(Map.of(0, 20.5f, 1, 19.5f)));
    }

    @Test
    void can_get_humidity_jalons() {
        assert(thermometer.getHumidityJalons().equals(Map.of(0, 0.5f, 1, 0.5f)));
    }

    @Test
    void can_add_temperature_jalon() {
        thermometer.addTemperatureJalon(2, 18.5f);
        assert(thermometer.getTemperatureJalons().equals(Map.of(0, 20.5f, 1, 19.5f, 2, 18.5f)));
    }

    @Test
    void can_add_humidity_jalon() {
        thermometer.addHumidityJalon(2, 0.5f);
        assert(thermometer.getHumidityJalons().equals(Map.of(0, 0.5f, 1, 0.5f, 2, 0.5f)));
    }

    @Test
    void can_get_measure_to_reach() {
        assert(thermometer.getMeasureToReach(jalons)>=18 && thermometer.getMeasureToReach(jalons)<=22);
    }

    @Test
    void can_get_measure_to_reach_with_one_jalon() {
        Map<Integer,Float> jalons = Map.of(0, 20.5f);
        assert(thermometer.getMeasureToReach(jalons)==20.5f);
    }
}
