package stas.thermometer.infrastructures.dtos;

import java.sql.Timestamp;

public record MeasureDTO(double Observed, String ThermometerName, String Type, Timestamp Date) {}
