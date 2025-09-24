package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.domains.constants.Constant;

public class ConstantTest {

    @Test
    public void should_return_right_constant() {
        assert(Constant.MEASUREMENT_LIMIT == 20);
        assert(Constant.MIN_JALONS == 1);
        assert(Constant.DIFFERENCE == 10);
    }
}
