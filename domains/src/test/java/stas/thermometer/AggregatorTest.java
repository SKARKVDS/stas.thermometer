package stas.thermometer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import stas.thermometer.domains.Thermometer;
import stas.thermometer.domains.aggregators.HumidityAggregator;
import stas.thermometer.domains.aggregators.TemperatureAggregator;

import stas.thermometer.domains.interfaces.MeasureRepository;
import stas.thermometer.domains.interfaces.ThermometerPresenterObserver;

import java.util.HashMap;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class AggregatorTest {
    private TemperatureAggregator temperatureAggregatorMock;
    private HumidityAggregator humidityAggregatorMock;
    @Mock
    private ThermometerPresenterObserver subscriberMock;
        @BeforeEach
    public void setUp() {
        // Arrange
        Thermometer thermometer = new Thermometer("test",new HashMap<>(),new HashMap<>(),new HashMap<>());
        thermometer.addFormat("temperature", "00,00°");
        thermometer.addFormat("datetime", "dd/MM/yyyy HH:mm");
        thermometer.addFormat("humidity", "0%");
        thermometer.addTemperatureJalon(0, 19);
        thermometer.addHumidityJalon(0, 0.5f);
        MeasureRepository repository = Mockito.mock(MeasureRepository.class);
        temperatureAggregatorMock = new TemperatureAggregator(thermometer,repository);
        humidityAggregatorMock = new HumidityAggregator(thermometer,repository);
        subscriberMock = Mockito.mock(ThermometerPresenterObserver.class);
        temperatureAggregatorMock.subscribe(subscriberMock);
        humidityAggregatorMock.subscribe(subscriberMock);
    }

    @Test
    public void should_measure_temperature_when_20_measurements() {
        // Act
        for(int i = 0; i < 21; i++){
            temperatureAggregatorMock.update(20);
        }

        // Assert
        verify(subscriberMock).updateTemperature(anyString());
    }

    @Test
    public void should_not_measure_temperature_when_less_than_20_measurements() {
        // Act
        for(int i = 0; i < 19; i++){
            temperatureAggregatorMock.update(20);
        }

        // Assert
        verify(subscriberMock,times(0)).updateTemperature(anyString());
    }

    @Test
    public void should_measure_humidity_when_20_measurements() {
        // Act
        for(int i = 0; i < 21; i++){
            humidityAggregatorMock.update(20);
        }

        // Assert
        verify(subscriberMock).updateHumidity(anyString());
    }
    @Test
    public void should_not_measure_humidity_when_less_than_20_measurements() {
        // Act
        for(int i = 0; i < 19; i++){
            humidityAggregatorMock.update(20);
        }

        // Assert
        verify(subscriberMock,times(0)).updateHumidity(anyString());
    }
}


