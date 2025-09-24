package stas.thermometer.infrastructures;

import stas.thermometer.infrastructures.exception.RepositoryException;
import stas.thermometer.infrastructures.interfaces.DataMapper;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseDataMapper<T> implements DataMapper<T> {
    private String connectionString = null;
    private final String tableName;
    private final Class<T> entityClass;
    private final Connection connection;

    public DatabaseDataMapper(Class<T> entityClass, Connection connection, String tableName, String... connectionString) throws RepositoryException{
        this.entityClass = entityClass;
        if (connectionString.length > 0) {
            this.connectionString = connectionString[0];
        }
        try {
            this.connection = connection != null ? connection : DriverManager.getConnection(this.connectionString);
            this.tableName = tableName;
        } catch (IllegalArgumentException |
                 SecurityException | SQLException e) {
            throw new RepositoryException("unable to connect to the database");
        }
    }
    public String getConnectionString() {
        return connectionString;
    }
    @Override
    public int save(T entity) throws RepositoryException{
        Field[] fields = getAllFields(entityClass);
        String insertQuery = getInsertQuery(fields);
        if (connection != null) {
            return executePrepareStatementSave(connection, insertQuery, fields, entity);
        }
        else {
            try (Connection connection = DriverManager.getConnection(connectionString)) {
                return executePrepareStatementSave(connection, insertQuery, fields, entity);
            }
            catch (SQLException e) {
                throw new RepositoryException("unable to insert data");
            }
        }
    }

    private String getInsertQuery(Field[] fields) {

        StringBuilder columns = new StringBuilder();
        StringBuilder values = new StringBuilder();

        for (Field field : fields) {
            String columnName = field.getName().toUpperCase(Locale.FRENCH);
            columns.append(columnName).append(", ");
            values.append("?, ");
        }

        // Supprimer la virgule en trop à la fin des clauses
        columns.delete(columns.length() - 2, columns.length());
        values.delete(values.length() - 2, values.length());

        return "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + values + ")";
    }

    private int executePrepareStatementSave(Connection connection, String insertQuery, Field[] fields, T entity) throws RepositoryException {
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
            int parameterIndex = 1;

            // Définir les valeurs des paramètres dans la clause VALUES
            for (Field field : fields) {
                field.setAccessible(true);
                Object columnValue = field.get(entity);
                preparedStatement.setObject(parameterIndex++, columnValue);
            }

            // Exécuter l'insertion
            preparedStatement.execute();
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Aucune clé générée après l'insertion.");
                }
            }
        }
        catch (SQLException | IllegalAccessException e) {
            throw new RepositoryException("unable to insert data");
        }
    }

    private Field[] getAllFields(Class<T> clazz) {
        List<Field> fields = new ArrayList<>();
        for(Field field : clazz.getDeclaredFields()){
            field.setAccessible(true);
            fields.add(field);
        }
        return fields.toArray(new Field[0]);
    }
}
