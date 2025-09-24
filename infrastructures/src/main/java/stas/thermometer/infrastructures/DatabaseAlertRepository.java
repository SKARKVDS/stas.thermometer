package stas.thermometer.infrastructures;

import stas.thermometer.infrastructures.dtos.AlertDTO;
import stas.thermometer.infrastructures.exception.RepositoryException;

import java.sql.Connection;

public class DatabaseAlertRepository extends DatabaseDataMapper<AlertDTO> {
    public DatabaseAlertRepository(Connection connection) throws RepositoryException {
        super(AlertDTO.class, connection, "Alerts");
    }

    @Override
    public int save(AlertDTO alertModel) throws RepositoryException {
        try {
            return super.save(alertModel);
        } catch (RepositoryException e) {
            throw new RepositoryException(e.getMessage());
        }
    }
}
