package stas.thermometer.presentations.interfaces;

public interface MainViewInterface {
    void displayThermometerName(String name);
    void displayMeasure(String measure);
    void subscribe(ThermometerViewObserver subscriber);
    void displayAlert(String message);
    void startInputLoop();
    void displayString(String message);
    void displayHelp();
}
