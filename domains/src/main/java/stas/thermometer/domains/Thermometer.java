package stas.thermometer.domains;

import stas.thermometer.domains.interfaces.FormatInterface;

import java.text.DecimalFormat;
import java.time.LocalDateTime;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static stas.thermometer.domains.constants.Constant.MIN_JALONS;

public record Thermometer(String Name, Map<String, FormatInterface> Formats, Map<Integer,Float> TemperatureJalons, Map<Integer,Float> HumidityJalons) {
    public void addFormat(String formatName, String format){
        Formats.put(formatName, value -> {
            if(value instanceof Float || value instanceof Double){
                DecimalFormat decimalFormat = new DecimalFormat(format);
                return decimalFormat.format(value);
            } else if (value instanceof ZonedDateTime){
                DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(format);
                return dateTimeFormatter.format((ZonedDateTime) value);
            }
            return value.toString();
        });
    }
    public FormatInterface getFormat(String formatName){
        return Formats.get(formatName);
    }
    public float getMeasureToReach(Map<Integer,Float> jalons) {
        if(jalons.size()==MIN_JALONS){
            return jalons.get(0);
        }
        LocalDateTime date = LocalDateTime.now();
        int heure = date.getHour();
        List<Integer> jalonsHours = new ArrayList<>();
        fillHoursJalons(jalonsHours,jalons.size());
        int previousHourJalon = jalonsHours.stream().filter(h -> h <= heure).max(Integer::compareTo).orElse(0);
        int nextHourJalon = jalonsHours.stream().filter(h -> h > heure).min(Integer::compareTo).orElse(0);
        float position = (float) (heure - previousHourJalon) / (nextHourJalon - previousHourJalon);
        return (jalons.get(jalonsHours.indexOf(previousHourJalon)) + (jalons.get(jalonsHours.indexOf(nextHourJalon)) - jalons.get(jalonsHours.indexOf(previousHourJalon))) * position);
    }
    private void fillHoursJalons(List<Integer> jalonsHours,int size){
        for(int i = 0; i < size; i++){
            jalonsHours.add(i*(24/ size));
        }
    }
    public Map<Integer, Float> getHumidityJalons() {
        return HumidityJalons;
    }
    public Map<Integer, Float> getTemperatureJalons() {
        return TemperatureJalons;
    }
    public void addTemperatureJalon(int heure, float temperature) {
        TemperatureJalons.put(heure, temperature);
    }
    public void addHumidityJalon(int heure, float humidity) {
        HumidityJalons.put(heure, humidity);
    }
}
