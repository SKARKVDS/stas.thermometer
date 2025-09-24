package stas.thermometer.infrastructures;

import stas.thermometer.domains.Alert;
import stas.thermometer.infrastructures.dtos.AlertDTO;

public class AlertMapper {
    public static AlertDTO mapToDTO(Alert alert, int measureId) {
        return new AlertDTO(alert.Expected(), measureId);
    }
}