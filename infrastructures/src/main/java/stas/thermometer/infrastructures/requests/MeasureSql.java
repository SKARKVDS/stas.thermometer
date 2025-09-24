package stas.thermometer.infrastructures.requests;

public class MeasureSql {
    public static final String C_T_MEASURE =
            "CREATE TABLE IF NOT EXISTS Measure " +
                    "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "value FLOAT NOT NULL, " +
                        "type VARCHAR(60) NOT NULL, " +
                        "date DATE NOT NULL," +
                    ")";
    public static final String INSERT = "INSERT INTO Measure (value, type, date) VALUES (?, ?, ?)";
    public static final String SELECT_ID = "SELECT id FROM Measure WHERE type = ? AND date = ? AND value = ?";
    public static final String INSERT_WITH_ALERT = "INSERT INTO Measure (value, type, date) VALUES (?, ?, ?)"; // transform this into a transaction
}
