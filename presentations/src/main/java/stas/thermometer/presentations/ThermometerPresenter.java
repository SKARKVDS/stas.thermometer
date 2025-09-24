package stas.thermometer.presentations;

import stas.thermometer.domains.interfaces.ThermometerPresenterObserver;
import stas.thermometer.domains.Thermometer;
import stas.thermometer.domains.probes.HumidityProbe;
import stas.thermometer.domains.probes.TemperatureProbe;
import stas.thermometer.presentations.handlers.*;
import stas.thermometer.presentations.interfaces.MainViewInterface;
import stas.thermometer.presentations.interfaces.ThermometerViewObserver;

public class ThermometerPresenter implements ThermometerPresenterObserver, ThermometerViewObserver {
    private boolean isTemperature;
    private final MainViewInterface view;
    private Thermometer thermometer;
    private TemperatureProbe temperatureProbe;
    private HumidityProbe humidityProbe;
    public ThermometerPresenter(MainViewInterface view) {
        this.view = view;
    }
    public void setThermometer(Thermometer thermometer) {
        isTemperature = true;
        this.thermometer = thermometer;
        display();
    }
    public void start(){
        view.startInputLoop();
    }
    private void display() {
        view.displayThermometerName(thermometer.Name());
    }
    @Override
    public void updateTemperature(String temperature) {
        view.displayMeasure(temperature);
    }
    @Override
    public void updateHumidity(String humidity) {
        view.displayMeasure(humidity);
    }
    @Override
    public void notifyAlert(String message) {
        view.displayAlert(message);
    }

    @Override
    public void notifyError(Exception e) {
        view.displayString(e.getMessage());
    }

    public void raise() {
        if(isTemperature){
            temperatureProbe.raiseTemperature();
        }else {
            humidityProbe.raiseHumidity();
        }
    }
    public void mitigate() {
        if(isTemperature){
            temperatureProbe.mitigateTemperature();
        }else {
            humidityProbe.mitigateHumidity();
        }
    }
    public void switchMode() {
        isTemperature = !isTemperature;
    }
    @Override
    public void sendUserInput(String userInput) {
        if(!getHandler().handle(userInput)){
            view.displayString("Unknown command");
        }
    }

    private ProceedUserInputHandler getHandler() {
        ProceedUserInputHandler proceedUserInputHandler = new ProceedUserInputHandler(view);
        proceedUserInputHandler.setNextHandler(new RaiseHandler(this,view))
                .setNextHandler(new MitigateHandler(this,view))
                .setNextHandler(new SwitchHandler(this,view,isTemperature))
                .setNextHandler(new HelpHandler(view));
        return proceedUserInputHandler;
    }

    public void setTemperatureProbe(TemperatureProbe temperatureProbe) {
        this.temperatureProbe = temperatureProbe;
        temperatureProbe.setThermometer(thermometer);
    }

    public void setHumidityProbe(HumidityProbe humidityProbe) {
        this.humidityProbe = humidityProbe;
        humidityProbe.setThermometer(thermometer);
    }
}
