package stas.thermometer.infrastructures.factory;

import stas.thermometer.domains.Configuration;
import stas.thermometer.domains.interfaces.ConfigurationReader;
import stas.thermometer.infrastructures.IniConfigurationReader;
import stas.thermometer.infrastructures.exception.*;

import java.util.regex.Matcher;

import static stas.thermometer.domains.constants.Regex.*;

public class ConfigurationFactory implements ConfigurationReader {
    private String content;
    private final IniConfigurationReader iniConfigurationReader;

    public ConfigurationFactory(String[] arguments) {
        this.iniConfigurationReader = new IniConfigurationReader(arguments);
    }

    public Configuration create() throws RepositoryException {
        Configuration configuration = new Configuration();
        try {
            content = iniConfigurationReader.getContent();
            fillConfiguration(configuration);
        } catch (Exception e) {
            throw new RepositoryException(e.getMessage());
        }
        return configuration;
    }

    @Override
    public Configuration getConfiguration() throws Exception {
        return create();
    }

    // refactor this method and reduce the ncss
    private void fillConfiguration(Configuration configuration) throws Exception {
        fillThermometerName(configuration);
        fillFormats(configuration);
        fillTemperatureJalon(configuration);
        fillHumidityJalon(configuration);
        fillDbConfig(configuration);
    }

    private void fillThermometerName(Configuration configuration) throws NoPropertyNameException {
        Matcher thermometerName = THERMOMETER_NAME_PATTERN.matcher(content);
        if(thermometerName.find()){
            configuration.SetName(thermometerName.group("name"));
        } else {
            throw new NoPropertyNameException("missing required property name");
        }
    }

    private void fillFormats(Configuration configuration) throws NoPropertyFormatException {
        Matcher format = FORMAT_PATTERN.matcher(content);
        while (format.find()){
            configuration.AddFormat(format.group("formatName"), format.group("format"));
        }
        if(configuration.GetFormats().isEmpty()){
            throw new NoPropertyFormatException("missing required property format");
        }
    }

    private void fillTemperatureJalon(Configuration configuration) throws NoPropertyJalonsException {
        Matcher temperatureProfil = TEMPERATURE_JALON_PATTERN.matcher(content);
        while (temperatureProfil.find()) {
            configuration.AddTemperatureJalon(Integer.parseInt(temperatureProfil.group("jalon")), Float.parseFloat(temperatureProfil.group("temperature")));
        }
        if (!configuration.hadTemperatureJalons()){
            throw new NoPropertyJalonsException("missing required property temperature jalons");
        }
    }

    private void fillHumidityJalon(Configuration configuration) throws NoPropertyJalonsException {
        Matcher humidityProfil = HUMIDITY_JALON_PATTERN.matcher(content);
        while (humidityProfil.find()){
            configuration.AddHumidityJalon(Integer.parseInt(humidityProfil.group("jalon")), Float.parseFloat(humidityProfil.group("humidity")));
        }
        if (!configuration.hadHumidityJalons()){
            throw new NoPropertyJalonsException("missing required property humidity jalons");
        }
    }

    private void fillDbConfig(Configuration configuration) throws NoPropertyDbException {
        Matcher dbConfig = DB_CONFIG_PATTERN.matcher(content);
        while (dbConfig.find()){
            configuration.AddDbConfig(dbConfig.group("key"), dbConfig.group("value"));
        }
        if (configuration.GetDbConfig()==null){
            throw new NoPropertyDbException("missing required property db config");
        }
    }
}
