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

public class TemperatureAggregator implements AggregatorObserver {
    private final Thermometer thermometer;
    private final List<ThermometerPresenterObserver> subscribers;
    private int count;
    private double total;
    private final MeasureRepository repository;
    public TemperatureAggregator(Thermometer thermometer, MeasureRepository repository) {
        this.thermometer = thermometer;
        this.repository = repository;
        subscribers = new ArrayList<>();
        count = 0;
        total = 0;
    }
    private void measurement(){
        double temperature = total/count;
        count = 0;
        total = 0;
        verifyMeasure(temperature);
    }
    private void verifyMeasure(double temperature) {
        double measureToReach = thermometer.getMeasureToReach(thermometer.getTemperatureJalons());
        launchAlertIfNecessary(temperature, measureToReach);
    }
    private void notifySubscribers(double observedTemperature, double expectedTemperature, boolean isMeasurement, String message) {
        FormatInterface measureFormat = thermometer.getFormat("temperature");
        FormatInterface dateFormatter = thermometer.getFormat("datetime");
        ZonedDateTime date = ZonedDateTime.now();
        for(ThermometerPresenterObserver subscriber : subscribers){
            subscriber.updateTemperature("mesure de temperature " + measureFormat.format(observedTemperature) + ", "+ dateFormatter.format(date));
            if(!isMeasurement){
                subscriber.notifyAlert(message);
            }
        }
        Measure measure = new Measure(observedTemperature, thermometer.Name(), "temperature",date);
        save(measure, expectedTemperature, isMeasurement);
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
    private void addTemperature(double temperature){
        total+=temperature;
        count++;
        if(count % MEASUREMENT_LIMIT == 0){
            measurement();
        }
    }
    public void subscribe(ThermometerPresenterObserver subscriber){
        subscribers.add(subscriber);
    }
    @Override
    public void update(double temperature) {
        addTemperature(temperature);
    }
    private void launchAlertIfNecessary(double measure, double measureToReach) {
        double difference = (measure - measureToReach) / measureToReach * 100;
        FormatInterface temperatureFormater = thermometer.getFormat("temperature");
        String message = "";
        if (difference > DIFFERENCE) {
            message = "!! Alerte Surchauffe, la température attendue est " + temperatureFormater.format(measureToReach) + ", l'écart de température est de " + temperatureFormater.format(measure - measureToReach) + " !!";
            notifySubscribers(measure, measureToReach, false, message);
        }else if (difference < -DIFFERENCE) {
            message = "!! Alerte Refroidissement, la température attendue est " + temperatureFormater.format(measureToReach) + ", l'écart de température est de " + temperatureFormater.format(measure - measureToReach) + " !!";
            notifySubscribers(measure, measureToReach, false, message);
        }else {
            notifySubscribers(measure, measureToReach, true, message);
        }
    }
}
