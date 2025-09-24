package stas.thermometer.app;

// Dépendances tierces
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import stas.thermometer.domains.*;
import stas.thermometer.domains.aggregators.HumidityAggregator;
import stas.thermometer.domains.aggregators.TemperatureAggregator;
import stas.thermometer.domains.probes.HumidityProbe;
import stas.thermometer.domains.probes.TemperatureProbe;
import stas.thermometer.infrastructures.DatabaseMeasureRepository;
import stas.thermometer.domains.interfaces.MeasureRepository;
import stas.thermometer.infrastructures.factory.ConfigurationFactory;
import stas.thermometer.presentations.ThermometerPresenter;
import stas.thermometer.presentations.interfaces.MainViewInterface;
import stas.thermometer.views.MainView;

// Dépendances propres
import java.util.concurrent.*;

public class App {
    private static final Logger LOG = LogManager.getLogger("stas");

    public static void main(String[] args) {
        // récupération de la configuration
        ConfigurationFactory configurationFactory = new ConfigurationFactory(args);
        Configuration configuration;

        TemperatureProbe temperatureProbe = new TemperatureProbe();
        HumidityProbe humidityProbe = new HumidityProbe();

        // construire les objets de la vue et du présentateur
        MainViewInterface view = new MainView();
        ThermometerPresenter presenter = new ThermometerPresenter(view);
        view.subscribe(presenter);

        var probeScheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        //Exécute la tache tout de suite et la répète toutes les 2 secondes
        try {
            configuration = configurationFactory.getConfiguration();
            // récupération du thermomètre
            Thermometer thermometer = configuration.GetThermometer();

            // ajout du thermometre au présentateur
            presenter.setThermometer(thermometer);

            // ajout des sondes au presentateur
            presenter.setTemperatureProbe(temperatureProbe);
            presenter.setHumidityProbe(humidityProbe);

            // ajout du repository au présentateur
            MeasureRepository databaseMeasureRepository = new DatabaseMeasureRepository(configuration.GetDbConfig().getConnectionString());

            // creation des aggregators
            TemperatureAggregator temperatureAggregator = new TemperatureAggregator(thermometer,databaseMeasureRepository);
            HumidityAggregator humidityAggregator = new HumidityAggregator(thermometer,databaseMeasureRepository);

            // creation de la tache de rafraichissement des mesures
            var probeTask = new RefreshProbeTask(temperatureProbe,humidityProbe);

            // abonnement des aggregators a la sonde
            temperatureProbe.subscribe(temperatureAggregator);
            humidityProbe.subscribe(humidityAggregator);

            // abonnement de la vue a aggregator
            temperatureAggregator.subscribe(presenter);
            humidityAggregator.subscribe(presenter);

            // lance la tache de rafraichissement de la sonde
            probeScheduledExecutor.scheduleAtFixedRate(probeTask, 0, 100, TimeUnit.MILLISECONDS);

            // démarrage du présentateur et donc de la vue
            presenter.start();
        } catch (Exception e) {
            LOG.error(e.getMessage());
        }
        probeScheduledExecutor.shutdown();
    }
}

/**
 * Représente une boucle principale à demander un rafraichissement de la sonde.
 * */
class RefreshProbeTask implements Runnable {
    private final TemperatureProbe temperatureProbe;
    private final HumidityProbe humidityProbe;
    public RefreshProbeTask(TemperatureProbe temperatureProbe, HumidityProbe humidityProbe) {
        this.temperatureProbe = temperatureProbe;
        this.humidityProbe = humidityProbe;
    }
    @Override
    public void run() {
        try {
            temperatureProbe.generateTemperature();
            humidityProbe.generateHumidity();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
