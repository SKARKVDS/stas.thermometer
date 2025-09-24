package stas.thermometer.views;

// pas sure

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import stas.thermometer.presentations.interfaces.MainViewInterface;
import stas.thermometer.presentations.interfaces.ThermometerViewObserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MainView implements MainViewInterface {
    private final List<ThermometerViewObserver> presenters;
    private static final Logger LOG = LogManager.getLogger("stas");
    public MainView() {
        presenters = new ArrayList<>();
    }
    @Override
    public void subscribe(ThermometerViewObserver presenter) {
        presenters.add(presenter);
    }
    @Override
    public void displayAlert(String message) {
        LOG.info(message);
    }
    @Override
    public void startInputLoop() {
        inputMainLoop();
    }
    @Override
    public void displayString(String message) {
        LOG.info(message);
    }
    @Override
    public void displayHelp() {
        LOG.info("Available commands:");
        LOG.info("q: quit");
        LOG.info("r: raise");
        LOG.info("m: mitigate");
        LOG.info("s: switch mode");
    }
    private void sendUserInputToPresenters(String cmd){
        for(ThermometerViewObserver presenter : presenters){
            presenter.sendUserInput(cmd);
        }
    }
    @Override
    public void displayThermometerName(String name) {
        LOG.info("Thermometer name: " + name);
    }
    @Override
    public void displayMeasure(String temperature) {
        LOG.info(temperature);
    }
    private void inputMainLoop() {
        try(var input = new BufferedReader(new InputStreamReader(System.in))) {
            boolean quitRequested = false;
            do {
                String cmd = input.readLine();
                if(cmd.strip().equals("q")) {
                    quitRequested = true;
                }
                sendUserInputToPresenters(cmd);
            } while (!quitRequested);
        } catch (IOException e) {
            LOG.error("Error while getting the standard input stream");
            LOG.error(e.getMessage());
        }
    }
}