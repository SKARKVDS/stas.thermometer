package stas.thermometer.presentations.handlers;

import stas.thermometer.presentations.interfaces.MainViewInterface;

public class ProceedUserInputHandler extends Handler {
    private final MainViewInterface mainView;
    public ProceedUserInputHandler(MainViewInterface mainView) {
        this.mainView = mainView;
    }
    @Override
    public boolean handle(String userInput) {
        if ("q".equals(userInput)) {
            mainView.displayString("GoodBye");
            return true;
        }
        return handleNext(userInput);
    }
}
