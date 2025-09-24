package stas.thermometer.domains.interfaces;

import stas.thermometer.domains.Configuration;

public interface ConfigurationReader {
    Configuration getConfiguration() throws Exception;
}
