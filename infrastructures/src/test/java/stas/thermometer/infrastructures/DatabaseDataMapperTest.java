package stas.thermometer.infrastructures;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import stas.thermometer.domains.Alert;
import stas.thermometer.domains.DbConfig;
import stas.thermometer.domains.Measure;

import java.sql.DriverManager;
import java.sql.Timestamp;
import java.time.ZonedDateTime;

public class DatabaseDataMapperTest {
    private static DatabaseMeasureRepository databaseMeasureRepository;
    private String SelectAllMeasuresQuery = "SELECT * FROM Measures";

    private String SelectAllAlertsQuery = "SELECT * FROM Alerts";
    private static String DropTableAlerts = "DROP TABLE IF EXISTS 'Alerts';";
    private static String DropTableMeasures = "DROP TABLE IF EXISTS 'Measures';";
    private static String CreateTableMeasures =
            "    CREATE TABLE Measures(" +
            "    ID              INTEGER" +
            "                    primary key AUTOINCREMENT," +
            "    THERMOMETERNAME varchar(50)  null," +
            "    TYPE            varchar(50)  null," +
            "    OBSERVED        double(4, 2) null," +
            "    DATE            datetime     null);";
    private static String CreateTableAlerts =
            "    CREATE TABLE Alerts(" +
            "    ID        INTEGER" +
            "                   primary key AUTOINCREMENT," +
            "    EXPECTED  double(4, 2) null," +
            "    MEASUREID INTEGER          not null," +
            "    constraint measureId" +
            "    foreign key (MEASUREID) references Measures (ID));";
    private static DbConfig dbConfig;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        dbConfig = new DbConfig("jdbc:sqlite:test.db", "admin", "admin", true);
        databaseMeasureRepository = new DatabaseMeasureRepository(dbConfig.getConnectionString());
    }
    @BeforeEach
    public void setUp() throws Exception {
        var connection = DriverManager.getConnection(dbConfig.getConnectionString());
        var statement = connection.createStatement();
        statement.executeUpdate(DropTableAlerts);
        statement.executeUpdate(DropTableMeasures);
        statement.executeUpdate(CreateTableMeasures);
        statement.executeUpdate(CreateTableAlerts);
    }

    @Test
    public void  should_save_measure_correctly() throws Exception {
        // Arrange
        Measure measure = new Measure(20,"Chambre", "temperature", ZonedDateTime.now());

        // Act
        databaseMeasureRepository.saveMeasure(measure);

        // Assert
        try(var connection = DriverManager.getConnection(databaseMeasureRepository.getConnectionString());
            var statement = connection.createStatement()){
            var resultSet = statement.executeQuery(SelectAllMeasuresQuery);
            resultSet.next();
            assert resultSet.getDouble("OBSERVED") == 20;
            assert resultSet.getString("THERMOMETERNAME").equals("Chambre");
            assert resultSet.getString("TYPE").equals("temperature");
            assert resultSet.getTimestamp("DATE").toLocalDateTime().getYear() == ZonedDateTime.now().getYear();
        }
    }

    @Test
    public void  should_save_measure_with_alert_correctly() throws Exception {
        // Arrange
        ZonedDateTime zonedDateTime = ZonedDateTime.now();
        Measure measure = new Measure(27,"Chambre", "temperature", zonedDateTime);
        Alert alert = new Alert(20);

        // Act
        databaseMeasureRepository.saveMeasureWithAlert(measure, alert);

        // Assert
        try(var connection = DriverManager.getConnection(databaseMeasureRepository.getConnectionString());
            var statement = connection.createStatement()){
            var resultSet = statement.executeQuery(SelectAllMeasuresQuery);
            resultSet.next();
            assert resultSet.getDouble("OBSERVED") == 27;
            assert resultSet.getString("THERMOMETERNAME").equals("Chambre");
            assert resultSet.getString("TYPE").equals("temperature");
            assert resultSet.getTimestamp("DATE").getTime() == Timestamp.valueOf(zonedDateTime.toLocalDateTime()).getTime();
            resultSet = statement.executeQuery(SelectAllAlertsQuery);
            resultSet.next();
            assert resultSet.getDouble("EXPECTED") == 20;
        }
    }

    @Test
    public void should_not_save_measure_if_measure_has_null_parameters() throws Exception {
        // Arrange
        Measure measure = new Measure(20,"Chambre", "temperature", null);

        try {
            // Act
            databaseMeasureRepository.saveMeasure(measure);
        } catch (Exception e) {
            // Assert
            assert e.getMessage().equals("unable to insert data");
        }
    }
}
