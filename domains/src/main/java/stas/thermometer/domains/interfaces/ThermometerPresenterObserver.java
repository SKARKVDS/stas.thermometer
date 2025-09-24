package stas.thermometer.domains.interfaces;

public interface ThermometerPresenterObserver {
    void updateTemperature(String temperature);
    void updateHumidity(String humidity);
    void notifyAlert(String message);
    void notifyError(Exception e);
}
