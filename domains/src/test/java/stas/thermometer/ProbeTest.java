package stas.thermometer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import stas.thermometer.domains.aggregators.HumidityAggregator;
import stas.thermometer.domains.aggregators.TemperatureAggregator;
import stas.thermometer.domains.exceptions.NoHumidityProfilSetException;
import stas.thermometer.domains.exceptions.NoTemperatureProfilSetException;
import stas.thermometer.domains.probes.HumidityProbe;
import stas.thermometer.domains.probes.TemperatureProbe;

import stas.thermometer.domains.Thermometer;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

public class ProbeTest {
    private TemperatureProbe temperatureProbe;
    private HumidityProbe humidityProbe;
    @Mock
    private TemperatureAggregator temperatureAggregatorMock;
    @Mock
    private HumidityAggregator humidityAggregatorMock;

    @BeforeEach
    public void setUp() {
        Thermometer thermometer = new Thermometer("test",new HashMap<>(),new HashMap<>(),new HashMap<>());
        thermometer.addFormat("Celsius", "00,00°");
        thermometer.addFormat("datetime", "dd/MM/yyyy HH:mm");
        thermometer.addFormat("humidity", "0%");
        thermometer.addTemperatureJalon(0, 19);
        thermometer.addHumidityJalon(0, 19);
        temperatureProbe = new TemperatureProbe();
        temperatureProbe.setThermometer(thermometer);
        temperatureAggregatorMock = Mockito.mock(TemperatureAggregator.class);
        temperatureProbe.subscribe(temperatureAggregatorMock);
        humidityProbe = new HumidityProbe();
        humidityProbe.setThermometer(thermometer);
        humidityAggregatorMock = Mockito.mock(HumidityAggregator.class);
        humidityProbe.subscribe(humidityAggregatorMock);
    }

    @Test
    public void should_throw_exception_when_no_profil_set_to_temperature_probe() {
        TemperatureProbe probe = new TemperatureProbe();
        assertThrows(NoTemperatureProfilSetException.class, probe::generateTemperature);
    }

    @Test
    public void should_throw_exception_when_no_profil_set_to_humidity_probe() {
        HumidityProbe probe = new HumidityProbe();
        assertThrows(NoHumidityProfilSetException.class, probe::generateHumidity);
    }

    @Test
    public void should_notify_aggregator_when_temperature_generated() throws Exception {
        temperatureProbe.generateTemperature();
        verify(temperatureAggregatorMock).update(Mockito.anyDouble());
    }

    @Test
    public void should_notify_aggregator_when_humidity_generated() throws Exception {
        humidityProbe.generateHumidity();
        verify(humidityAggregatorMock).update(Mockito.anyDouble());
    }
}
