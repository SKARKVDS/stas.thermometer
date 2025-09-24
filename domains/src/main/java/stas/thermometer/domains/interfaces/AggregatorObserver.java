package stas.thermometer.domains.interfaces;

public interface AggregatorObserver {
    void update(double temperature);
}
