package stas.thermometer.domains.probes;

import stas.thermometer.domains.Thermometer;
import stas.thermometer.domains.interfaces.AggregatorObserver;
import stas.thermometer.domains.exceptions.NoHumidityProfilSetException;

import java.util.ArrayList;
import java.util.List;

public class HumidityProbe {
    private final List<AggregatorObserver> subscribers;
    private float profilHumidity = 0;
    private int increaseModifier = 0;
    private Thermometer thermometer;
    public HumidityProbe() {
        subscribers = new ArrayList<>();
    }
    public void setThermometer(Thermometer thermometer){
        this.thermometer = thermometer;
        setProfil(thermometer.getMeasureToReach(thermometer.getHumidityJalons()));
    }
    private void setProfil(float profilHumidity){
        this.profilHumidity = profilHumidity;
    }
    public void subscribe(AggregatorObserver aggregator){
        subscribers.add(aggregator);
    }
    private void notifySubscribers(float actualHumidity) {
        for(AggregatorObserver subscriber : subscribers){
            subscriber.update(actualHumidity);
        }
    }
    public void generateHumidity() throws Exception {
        if(profilHumidity == 0){
            throw new NoHumidityProfilSetException("Profil d'humidité non défini");
        }
        setProfil(thermometer.getMeasureToReach(thermometer.getHumidityJalons()));
        float actualHumidity = (float) ((Math.random() * 0.1 + (profilHumidity - 0.05)) + (0.04 * increaseModifier)); // a revoir
        notifySubscribers(actualHumidity);
    }

    public void raiseHumidity() {
        increaseModifier++;
    }

    public void mitigateHumidity() {
        increaseModifier--;
    }
}
