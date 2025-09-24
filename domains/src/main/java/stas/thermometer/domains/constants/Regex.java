package stas.thermometer.domains.constants;

import java.util.regex.Pattern;

public class Regex {
    public static final Pattern TEMPERATURE_JALON_PATTERN = Pattern.compile("t(?<jalon>[0-9]+)=(?<temperature>-?[0-9]+).*(?=\\n|$)");
    public static final Pattern HUMIDITY_JALON_PATTERN = Pattern.compile("h(?<jalon>[0-9]+)=(?<humidity>[0-1]+.[0-9]+).*(?=\\n|$)");
    public static final Pattern FORMAT_PATTERN = Pattern.compile("f.(?<formatName>[a-zA-Z]+)=(?<format>.*+).*(?=\\n|$)");
    public static final Pattern DB_CONFIG_PATTERN = Pattern.compile("db.(?<key>[a-zA-Z]+)=(?<value>.*+).*(?=\\n|$)");
    public static final Pattern THERMOMETER_NAME_PATTERN = Pattern.compile("room=(?<name>[a-zA-Z0-9 ]+).*(?=\\n|$)");
}
