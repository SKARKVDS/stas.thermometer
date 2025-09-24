package stas.thermometer.infrastructures;

import stas.thermometer.domains.Alert;
import stas.thermometer.domains.Measure;
import stas.thermometer.domains.interfaces.MeasureRepository;
import stas.thermometer.infrastructures.dtos.AlertDTO;
import stas.thermometer.infrastructures.dtos.MeasureDTO;
import stas.thermometer.infrastructures.exception.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseMeasureRepository extends DatabaseDataMapper<MeasureDTO> implements MeasureRepository {
    public DatabaseMeasureRepository(String connectionString) throws Exception {
        super(MeasureDTO.class,null, "Measures",connectionString);
    }

    @Override
    public void saveMeasure(Measure measure) throws RepositoryException {
        try(Connection connection = DriverManager.getConnection(super.getConnectionString())) {
            MeasureDTO measureModel = MeasureMapper.mapToDTO(measure);

            connection.setAutoCommit(false); // On désactive l'auto commit

            super.save(measureModel);

            connection.commit(); // Si tout se passe bien, on commit
        }catch (Exception e){
            throw new RepositoryException("unable to insert data");
        }
    }

    @Override
    public void saveMeasureWithAlert(Measure measure, Alert alert) throws RepositoryException {
        try(Connection connection = DriverManager.getConnection(super.getConnectionString())) {
            MeasureDTO measureDto = MeasureMapper.mapToDTO(measure);

            connection.setAutoCommit(false); // On désactive l'auto commit

            int id = this.save(measureDto);

            DatabaseAlertRepository databaseAlertRepository = new DatabaseAlertRepository(connection);

            AlertDTO alertDto = AlertMapper.mapToDTO(alert, id);

            databaseAlertRepository.save(alertDto);

            connection.commit(); // Si tout se passe bien, on commit
        }catch (SQLException e){
            throw new RepositoryException("unable to insert data ");
        }
    }

    @Override
    public int save(MeasureDTO measureModel) throws RepositoryException {
        try {
            return super.save(measureModel);
        } catch (RepositoryException e) {
            throw new RepositoryException(e.getMessage());
        }
    }
}
