package stas.thermometer.presentations.handlers;

import stas.thermometer.presentations.ThermometerPresenter;
import stas.thermometer.presentations.interfaces.MainViewInterface;

public class RaiseHandler extends Handler {
    private final MainViewInterface mainView;
    private final ThermometerPresenter presenter;
    public RaiseHandler(ThermometerPresenter presenter, MainViewInterface mainView) {
        this.mainView = mainView;
        this.presenter = presenter;
    }

    @Override
    public boolean handle(String userInput) {
        if ("r".equals(userInput)) {
            mainView.displayString("Raising");
            presenter.raise();
            return true;
        }
        return handleNext(userInput);
    }
}
