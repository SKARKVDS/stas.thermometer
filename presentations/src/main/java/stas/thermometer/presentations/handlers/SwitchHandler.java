package stas.thermometer.presentations.handlers;

import stas.thermometer.presentations.ThermometerPresenter;
import stas.thermometer.presentations.interfaces.MainViewInterface;

public class SwitchHandler extends Handler {
    private final MainViewInterface mainView;
    private final ThermometerPresenter presenter;
    private final boolean isTemperatureMode;
    public SwitchHandler(ThermometerPresenter presenter, MainViewInterface mainView, boolean isTemperatureMode) {
        this.mainView = mainView;
        this.presenter = presenter;
        this.isTemperatureMode = isTemperatureMode;
    }
    @Override
    public boolean handle(String userInput) {
        if ("s".equals(userInput)) {
            if(isTemperatureMode){
                mainView.displayString("Switch to Humidity Mode");
            }else {
                mainView.displayString("Switch to Temperature Mode");
            }
            presenter.switchMode();
            return true;
        }
        return handleNext(userInput);
    }
}
