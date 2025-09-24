package stas.thermometer.domains.probes;

import stas.thermometer.domains.Thermometer;
import stas.thermometer.domains.interfaces.AggregatorObserver;
import stas.thermometer.domains.exceptions.NoTemperatureProfilSetException;

import java.util.ArrayList;
import java.util.List;

public class TemperatureProbe {
    private final List<AggregatorObserver> subscribers;
    private float profilTemperature = 0;
    private int increaseModifier = 0;
    private Thermometer thermometer;
    public TemperatureProbe() {
        subscribers = new ArrayList<>();
    }
    public void setThermometer(Thermometer thermometer){
        this.thermometer = thermometer;
        setProfil(thermometer.getMeasureToReach(thermometer.getTemperatureJalons()));
    }
    private void setProfil(float profilTemperature){
        this.profilTemperature = profilTemperature;
    }
    public void subscribe(AggregatorObserver aggregator){
        subscribers.add(aggregator);
    }
    private void notifySubscribers(float actualTemperature) {
        for(AggregatorObserver aggregator : subscribers){
            aggregator.update(actualTemperature);
        }
    }
    public void generateTemperature() throws Exception {
        if(profilTemperature == 0){
            throw new NoTemperatureProfilSetException("Profil de température non défini");
        }
        setProfil(thermometer.getMeasureToReach(thermometer.getTemperatureJalons()));
        float actualTemperature = (float) ((Math.random() * 1 + (profilTemperature - 0.5))+0.5*increaseModifier);
        notifySubscribers(actualTemperature);
    }

    public void raiseTemperature() {
        increaseModifier++;
    }

    public void mitigateTemperature() {
        increaseModifier--;
    }
}


