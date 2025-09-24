package stas.thermometer.domains;

import stas.thermometer.domains.interfaces.FormatInterface;

import java.util.HashMap;
import java.util.Map;

public class Configuration {
    private final Map<String, String> dbConfig;
    private Thermometer thermometer;
    public Configuration(){
        dbConfig = new HashMap<>();
    }
    public void AddFormat(String formatName, String format){
        thermometer.addFormat(formatName, format);
    }
    public Map<String, FormatInterface> GetFormats(){
        return thermometer.Formats();
    }
    public void AddTemperatureJalon(int heure, float temperature){
        thermometer.addTemperatureJalon(heure, temperature);
    }
    public void AddHumidityJalon(int heure, float humidity){
        thermometer.addHumidityJalon(heure, humidity);
    }
    public void AddDbConfig(String key, String value){
        dbConfig.put(key, value);
    }
    public void SetName(String name) {
        thermometer = new Thermometer(name, new HashMap<>(), new HashMap<>(), new HashMap<>());
    }

    public Thermometer GetThermometer(){
        return thermometer;
    }

    public DbConfig GetDbConfig(){
        if (dbConfig.isEmpty()){
            return null;
        }
        return new DbConfig(dbConfig.get("ConnectionString"), dbConfig.get("Username"), dbConfig.get("Password"));
    }

    public boolean hadTemperatureJalons() {
        return !thermometer.TemperatureJalons().isEmpty();
    }

    public boolean hadHumidityJalons() {
        return !thermometer.HumidityJalons().isEmpty();
    }
}
