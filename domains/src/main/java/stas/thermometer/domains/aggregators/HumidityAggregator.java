package stas.thermometer.domains.aggregators;

import stas.thermometer.domains.Alert;
import stas.thermometer.domains.Measure;
import stas.thermometer.domains.Thermometer;
import stas.thermometer.domains.interfaces.AggregatorObserver;
import stas.thermometer.domains.interfaces.FormatInterface;
import stas.thermometer.domains.interfaces.MeasureRepository;
import stas.thermometer.domains.interfaces.ThermometerPresenterObserver;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import static stas.thermometer.domains.constants.Constant.DIFFERENCE;
import static stas.thermometer.domains.constants.Constant.MEASUREMENT_LIMIT;

public class HumidityAggregator implements AggregatorObserver {
    private final Thermometer thermometer;
    private final List<ThermometerPresenterObserver> subscribers;
    private int count;
    private double total;
    private final MeasureRepository repository;
    private static final double MAX_HUMIDITY = 1;
    public HumidityAggregator(Thermometer thermometer, MeasureRepository repository) {
        this.thermometer = thermometer;
        this.repository = repository;
        subscribers = new ArrayList<>();
        count = 0;
        total = 0;
    }
    private void measurement() {
        double humidity = total/count;
        count = 0;
        total = 0;
        if(humidity < 0){
            humidity = 0;
        } else if (humidity > MAX_HUMIDITY) {
            humidity = 1;
        }
        verifyMeasure(humidity);
    }
    private void verifyMeasure(double humidity) {
        double measureToReach = thermometer.getMeasureToReach(thermometer.getHumidityJalons());
        launchAlertIfNecessary(humidity, measureToReach);
    }
    private void notifySubscribers(double observedHumidity, double expectedHumidity, boolean isMeasurement, String message) {
        FormatInterface measureFormat = thermometer.getFormat("humidity");
        FormatInterface dateFormatter = thermometer.getFormat("datetime");
        ZonedDateTime date = ZonedDateTime.now();
        for(ThermometerPresenterObserver subscriber : subscribers){
            subscriber.updateHumidity("mesure d'humidité " + measureFormat.format(observedHumidity) + ", "+ dateFormatter.format(date));
            if(!isMeasurement){
                subscriber.notifyAlert(message);
            }
        }
        Measure measure = new Measure(observedHumidity, thermometer.Name(), "humidity", date);
        save(measure, expectedHumidity, isMeasurement);
    }
    private void save(Measure measure, double expectedMeasure, boolean isMeasurement) {
        try{
            if(isMeasurement){
                repository.saveMeasure(measure);
            }else {
                repository.saveMeasureWithAlert(measure,new Alert(expectedMeasure));
            }
        }catch (Exception e){
            for (ThermometerPresenterObserver subscriber : subscribers) {
                subscriber.notifyError(e);
            }
        }
    }
    private void addHumidity(double humidity){
        total+=humidity;
        count++;
        if(count % MEASUREMENT_LIMIT == 0){
            measurement();
        }
    }
    public void subscribe(ThermometerPresenterObserver subscriber){
        subscribers.add(subscriber);
    }
    @Override
    public void update(double humidity) {
        addHumidity(humidity);
    }
    private void launchAlertIfNecessary(double measure, double measureToReach){
        double difference = (measure - measureToReach) / measureToReach * 100;
        FormatInterface humidityFormat = thermometer.getFormat("humidity");
        String message = "";
        if(difference > DIFFERENCE){
            message = "!! Alerte Augmentation d'humidité, l'humidité attendue est "+humidityFormat.format(measureToReach)+", l'écart d'humidité est de "+humidityFormat.format(measure-measureToReach)+" !!";
            notifySubscribers(measure,measureToReach,false,message);
        }else if(difference < -DIFFERENCE){
            message = "!! Alerte Diminution d'humidité, l'humidité attendue est "+humidityFormat.format(measureToReach)+", l'écart d'humidité est de "+humidityFormat.format(measure-measureToReach)+" !!";
            notifySubscribers(measure,measureToReach,false,message);
        }else {
            notifySubscribers(measure,measureToReach,true,message);
        }
    }
}
