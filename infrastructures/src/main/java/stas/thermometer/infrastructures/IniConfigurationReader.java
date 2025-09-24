package stas.thermometer.infrastructures;

import joptsimple.OptionParser;
import joptsimple.OptionSet;
import stas.thermometer.infrastructures.exception.NoFileFoundException;
import stas.thermometer.infrastructures.exception.NoPathGivedException;
import stas.thermometer.infrastructures.exception.RepositoryException;

import java.io.BufferedReader;

public class IniConfigurationReader {
    private final String[] arguments;
    public IniConfigurationReader(String[] arguments) {
        this.arguments = arguments.clone();
    }
    private String parsePath(String[] arguments) throws Exception {
        try {
            OptionSet options = getOptionSet(arguments);
            String path = (String) options.valueOf("config-file");
            String currentDir = System.getProperty("user.dir");
            return currentDir+ "/src/main/resources/" + path;
        } catch (NoPathGivedException e) {
            throw new RepositoryException(e.getMessage());
        } catch (Exception e) {
            throw new RepositoryException("invalid configuration file argument");
        }
    }

    private static OptionSet getOptionSet(String[] arguments) throws NoPathGivedException{
        String cmd = String.join(" ", arguments);
        OptionParser parser = new OptionParser();
        parser.accepts("config-file").withRequiredArg();
        OptionSet options = parser.parse(cmd.split(" "));
        if (!options.has("config-file")) {
            throw new NoPathGivedException("missing required argument config-file");
        }
        return options;
    }

    public String getContent() throws Exception {
        String path = parsePath(arguments);
        try(var input = new BufferedReader(new java.io.FileReader(path))) {
            String line = input.readLine();
            StringBuilder content = new StringBuilder();
            while (line != null) {
                content.append(line).append("\n");
                line = input.readLine();
            }
            return content.toString();
        }catch (Exception e) {
            throw new NoFileFoundException("configuration file not found");
        }
    }

}
