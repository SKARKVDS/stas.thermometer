package stas.thermometer.infrastructures.requests;

public class AlertSql {
    public static final String C_T_ALERT =
            "CREATE TABLE IF NOT EXISTS Alert " +
                    "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "observedValue FLOAT NOT NULL, " +
                        "expectedValue FLOAT NOT NULL, " +
                        "type VARCHAR(60) NOT NULL, " +
                        "date DATE NOT NULL," +
                        "measureId INTEGER NOT NULL, " +
                        "FOREIGN KEY (measureId) REFERENCES Measure(id)" +
                    ")";
    public static final String INSERT = "INSERT INTO Alert (value, type, date, measureId) VALUES (?, ?, ?, ?)";
}
