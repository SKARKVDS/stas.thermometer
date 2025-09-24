package stas.thermometer.presentations.handlers;

import stas.thermometer.presentations.interfaces.MainViewInterface;

public class HelpHandler extends Handler {
    private final MainViewInterface mainView;
    public HelpHandler(MainViewInterface mainView) {
        this.mainView = mainView;
    }

    @Override
    public boolean handle(String userInput) {
        if ("h".equals(userInput)) {
            mainView.displayHelp();
            return true;
        }
        return handleNext(userInput);
    }
}
