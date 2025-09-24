package stas.thermometer.infrastructures.interfaces;

import stas.thermometer.infrastructures.exception.RepositoryException;

public interface DataMapper<T> {
    int save(T object) throws RepositoryException; // Enregistre un objet de type T
}
