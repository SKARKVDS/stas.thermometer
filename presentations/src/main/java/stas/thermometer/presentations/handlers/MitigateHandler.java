package stas.thermometer.presentations.handlers;

import stas.thermometer.presentations.ThermometerPresenter;
import stas.thermometer.presentations.interfaces.MainViewInterface;

public class MitigateHandler extends Handler{
    private final MainViewInterface mainView;
    private final ThermometerPresenter presenter;
    public MitigateHandler(ThermometerPresenter presenter, MainViewInterface mainView) {
        this.mainView = mainView;
        this.presenter = presenter;
    }

    @Override
    public boolean handle(String userInput) {
        if ("m".equals(userInput)) {
            mainView.displayString("Mitigating");
            presenter.mitigate();
            return true;
        }
        return handleNext(userInput);
    }
}
