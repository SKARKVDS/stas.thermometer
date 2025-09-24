package stas.thermometer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import stas.thermometer.domains.Configuration;

public class ConfigurationTest {
    private Configuration configuration;
    @BeforeEach
    public void setUp() {
        // Arrange
        configuration = new Configuration();
        configuration.SetName("Living room 1");
        configuration.AddFormat("temperature", "0°");
        configuration.AddFormat("humidity", "0%");
        configuration.AddHumidityJalon(0, 0.5f);
        configuration.AddTemperatureJalon(0, 20.0f);
        configuration.AddDbConfig("ConnectionString", "jdbc:mysql://192.168.132.200:13306/E200394");
        configuration.AddDbConfig("Username", "username");
        configuration.AddDbConfig("Password", "password");
    }

    @Test
    public void should_be_correctly_initialised() {
        assert(configuration.GetFormats().size()==2);
        assert(configuration.GetThermometer().Name() == "Living room 1");
        assert(configuration.GetThermometer().TemperatureJalons().get(0) == 20.0f);
        assert(configuration.GetThermometer().HumidityJalons().get(0) == 0.5f);
    }

    @Test
    public void should_return_db_config() {
        assert(configuration.GetDbConfig().getConnectionString().equals("jdbc:mysql://192.168.132.200:13306/E200394?user=username&password=password"));
    }

    @Test
    public void should_return_null_db_config() {
        Configuration configuration = new Configuration();
        Assertions.assertNull(configuration.GetDbConfig());
    }

    @Test
    public void should_return_true_humidity_jalons() {
        assert(configuration.hadHumidityJalons());
    }

    @Test
    public void should_return_false_humidity_jalons() {
        Configuration configuration = new Configuration();
        configuration.SetName("Living room 1");
        assert(!configuration.hadHumidityJalons());
    }

    @Test
    public void should_return_true_temperature_jalons() {
        assert(configuration.hadTemperatureJalons());
    }

    @Test
    public void should_return_false_temperature_jalons() {
        Configuration configuration = new Configuration();
        configuration.SetName("Living room 1");
        assert(!configuration.hadTemperatureJalons());
    }
}
