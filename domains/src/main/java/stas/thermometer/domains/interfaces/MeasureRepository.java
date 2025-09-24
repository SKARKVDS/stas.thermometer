package stas.thermometer.domains.interfaces;

import stas.thermometer.domains.Alert;
import stas.thermometer.domains.Measure;

public interface MeasureRepository {
    void saveMeasure(Measure measureModel) throws Exception;
    void saveMeasureWithAlert(Measure measureModel, Alert alertModel) throws Exception;
}
