package stas.thermometer.infrastructures;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import stas.thermometer.infrastructures.exception.NoFileFoundException;
import stas.thermometer.infrastructures.exception.RepositoryException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class IniConfigurationReaderTest {

    @Test
    public void should_not_throw_exception_when_get_content_is_called_on_a_valid_file() {
        String[] args = new String[]{"--config-file", "correct_name_file.ini"};
        IniConfigurationReader iniConfigurationReader = new IniConfigurationReader(args);
        assertDoesNotThrow(() -> {
            iniConfigurationReader.getContent();
        });
    }

    @Test
    public void should_throw_exception_when_get_content_is_called_on_a_invalid_file() {
        String[] args = new String[]{"--config-file", "fileNotExists.ini"};
        IniConfigurationReader iniConfigurationReader = new IniConfigurationReader(args);
        Assertions.assertThrows(NoFileFoundException.class, iniConfigurationReader::getContent);
    }

    @Test
    public void should_throw_exception_when_get_content_is_called_on_a_file_without_first_config_file_argument() {
        String[] args = new String[]{"fileNotExists.ini"};
        IniConfigurationReader iniConfigurationReader = new IniConfigurationReader(args);
        Assertions.assertThrows(RepositoryException.class, iniConfigurationReader::getContent);
    }

    @Test
    public void should_throw_exception_when_get_content_is_called_on_a_file_without_second_config_file_argument() {
        String[] args = new String[]{"--config-file"};
        IniConfigurationReader iniConfigurationReader = new IniConfigurationReader(args);
        Assertions.assertThrows(RepositoryException.class, iniConfigurationReader::getContent);
    }
}
