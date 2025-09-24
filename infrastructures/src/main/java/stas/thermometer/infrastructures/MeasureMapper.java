package stas.thermometer.infrastructures;

import stas.thermometer.domains.Measure;
import stas.thermometer.infrastructures.dtos.MeasureDTO;

import java.sql.Timestamp;

public class MeasureMapper {
    public static MeasureDTO mapToDTO(Measure measure) {
        return new MeasureDTO(measure.Observed(), measure.ThermometerName(), measure.Type(), Timestamp.valueOf(measure.Date().toLocalDateTime()));
    }
}
