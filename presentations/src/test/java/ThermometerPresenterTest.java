import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import stas.thermometer.domains.aggregators.TemperatureAggregator;
import stas.thermometer.domains.probes.HumidityProbe;
import stas.thermometer.domains.probes.TemperatureProbe;

import stas.thermometer.domains.Thermometer;
import stas.thermometer.presentations.ThermometerPresenter;
import stas.thermometer.presentations.interfaces.MainViewInterface;

import java.util.HashMap;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class ThermometerPresenterTest {
    @Mock
    private MainViewInterface view;

    @BeforeEach
    public void setUp() {
        view = Mockito.mock(MainViewInterface.class);

    }
    @Test
    public void should_display_thermometer_name() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        Thermometer thermometer = new Thermometer("thermometer",new HashMap<>(),new HashMap<>(),new HashMap<>());

        // Act
        presenter.setThermometer(thermometer);

        // Assert
        verify(view).displayThermometerName("thermometer");
    }

    @Test
    public void should_display_temperature() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        Thermometer thermometer = new Thermometer("thermometer",new HashMap<>(),new HashMap<>(),new HashMap<>());
        thermometer.addTemperatureJalon(0, 20);
        presenter.setThermometer(thermometer);

        // Act
        presenter.updateTemperature("20");

        // Assert
        verify(view,times(1)).displayMeasure(anyString());
    }

    @Test
    public void should_display_alert() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        Thermometer thermometer = new Thermometer("thermometer",new HashMap<>(),new HashMap<>(),new HashMap<>());
        thermometer.addFormat("temperature", "00,00°");
        thermometer.addFormat("datetime", "dd/MM/yyyy HH:mm");
        TemperatureProbe probe = new TemperatureProbe();
        TemperatureAggregator aggregator = new TemperatureAggregator(thermometer, null);
        thermometer.addTemperatureJalon(0, 20);
        probe.subscribe(aggregator);
        aggregator.subscribe(presenter);
        presenter.setThermometer(thermometer);

        // Act
        for (int i = 0; i < 20; i++) {
            aggregator.update(40);
        }

        // Assert
        verify(view,times(1)).displayAlert(anyString());
    }

    @Test
    public void should_raise_temperature() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        Thermometer thermometer = Mockito.mock(Thermometer.class);
        TemperatureProbe probe = Mockito.mock(TemperatureProbe.class);
        thermometer.addTemperatureJalon(0, 20);
        presenter.setTemperatureProbe(probe);
        presenter.setThermometer(thermometer);

        // Act
        presenter.raise();

        // Assert
        verify(probe,times(1)).raiseTemperature();
    }

    @Test
    public void should_mitigate_temperature() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        Thermometer thermometer = Mockito.mock(Thermometer.class);
        TemperatureProbe probe = Mockito.mock(TemperatureProbe.class);
        thermometer.addTemperatureJalon(0, 20);
        presenter.setThermometer(thermometer);
        presenter.setTemperatureProbe(probe);

        // Act
        presenter.mitigate();

        // Assert
        verify(probe,times(1)).mitigateTemperature();
    }

    @Test
    public void should_raise_humidity() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        Thermometer thermometer = Mockito.mock(Thermometer.class);
        HumidityProbe probe = Mockito.mock(HumidityProbe.class);
        thermometer.addHumidityJalon(0, 0.5f);
        presenter.setHumidityProbe(probe);
        presenter.setThermometer(thermometer);

        // Act
        presenter.switchMode();
        presenter.raise();

        // Assert
        verify(probe,times(1)).raiseHumidity();
    }

    @Test
    public void should_mitigate_humidity() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        Thermometer thermometer = Mockito.mock(Thermometer.class);
        HumidityProbe probe = Mockito.mock(HumidityProbe.class);
        thermometer.addHumidityJalon(0, 0.5f);
        presenter.setThermometer(thermometer);
        presenter.setHumidityProbe(probe);

        // Act
        presenter.switchMode();
        presenter.mitigate();

        // Assert
        verify(probe,times(1)).mitigateHumidity();
    }

    @Test
    public void should_update_humidity() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);

        // Act
        presenter.updateHumidity("20");

        // Assert
        verify(view,times(1)).displayMeasure(anyString());
    }

    @Test
    public void should_start_input_loop() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);

        // Act
        presenter.start();

        // Assert
        verify(view,times(1)).startInputLoop();
    }

    @Test
    public void should_react_to_user_input_help() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);

        // Act
        presenter.sendUserInput("h");

        // Assert
        verify(view,times(1)).displayHelp();
    }

    @Test
    public void should_react_to_user_input_when_an_unknown_command_is_type() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);

        // Act
        presenter.sendUserInput("t");

        // Assert
        verify(view,times(1)).displayString("Unknown command");
    }

    @Test
    public void should_react_to_user_input_when_switch_command_is_type() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);

        // Act
        presenter.sendUserInput("s");

        // Assert
        verify(view,times(1)).displayString(anyString());
    }


    @Test
    public void should_react_to_user_input_raise_after_switch() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        HumidityProbe probe = Mockito.mock(HumidityProbe.class);
        TemperatureProbe temperatureProbe = Mockito.mock(TemperatureProbe.class);
        presenter.setThermometer(new Thermometer("thermometer",new HashMap<>(),new HashMap<>(),new HashMap<>()));
        presenter.setHumidityProbe(probe);
        presenter.setTemperatureProbe(temperatureProbe);

        // Act
        presenter.sendUserInput("s");
        presenter.sendUserInput("r");

        // Assert
        verify(view,times(1)).displayString("Raising");
        verify(probe,times(1)).raiseHumidity();
    }

    @Test
    public void should_react_to_user_input_mitigate_after_switch() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        HumidityProbe probe = Mockito.mock(HumidityProbe.class);
        TemperatureProbe temperatureProbe = Mockito.mock(TemperatureProbe.class);
        presenter.setThermometer(new Thermometer("thermometer",new HashMap<>(),new HashMap<>(),new HashMap<>()));
        presenter.setHumidityProbe(probe);
        presenter.setTemperatureProbe(temperatureProbe);

        // Act
        presenter.sendUserInput("s");
        presenter.sendUserInput("m");

        // Assert
        verify(view,times(1)).displayString("Mitigating");
        verify(probe,times(1)).mitigateHumidity();
    }

    @Test
    public void should_react_to_user_input_raise() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        TemperatureProbe probe = Mockito.mock(TemperatureProbe.class);
        HumidityProbe humidityProbe = Mockito.mock(HumidityProbe.class);
        presenter.setThermometer(new Thermometer("thermometer",new HashMap<>(),new HashMap<>(),new HashMap<>()));
        presenter.setTemperatureProbe(probe);
        presenter.setHumidityProbe(humidityProbe);

        // Act
        presenter.sendUserInput("r");

        // Assert
        verify(view,times(1)).displayString("Raising");
        verify(probe,times(1)).raiseTemperature();
    }

    @Test
    public void should_react_to_user_input_mitigate() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        TemperatureProbe probe = Mockito.mock(TemperatureProbe.class);
        HumidityProbe humidityProbe = Mockito.mock(HumidityProbe.class);
        presenter.setThermometer(new Thermometer("thermometer",new HashMap<>(),new HashMap<>(),new HashMap<>()));
        presenter.setTemperatureProbe(probe);
        presenter.setHumidityProbe(humidityProbe);

        // Act
        presenter.sendUserInput("m");

        // Assert
        verify(view,times(1)).displayString("Mitigating");
        verify(probe,times(1)).mitigateTemperature();

        // Act for second time
        presenter.sendUserInput("s");
        presenter.sendUserInput("m");

        // Assert for second time
        verify(humidityProbe,times(1)).mitigateHumidity();
    }

    @Test
    public void should_react_to_user_input_quit() {
        // Arrange
        ThermometerPresenter presenter = new ThermometerPresenter(view);

        // Act
        presenter.sendUserInput("q");

        // Assert
        verify(view,times(1)).displayString("GoodBye");
    }
}
