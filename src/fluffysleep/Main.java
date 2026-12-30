package fluffysleep;

import LogColors.LogColors;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.swing.*;
import java.io.File;
import java.time.LocalTime;

/**
 * date: 2026-12-30
 * @author Sovren
 */
public class Main {
    public static final String version = "1.0.0";
    public static String username = System.getProperty("user.name");

    static void main() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String jsonOutput = gson.toJson(Config.defaultConfig);
        Config.doesConfigExist(jsonOutput);

        Config loadedConfig = Config.loadFile(gson, new File(Config.configFile),false);
        LocalTime bedtime = loadedConfig.getBedtime();
        LocalTime wakeUpTime = loadedConfig.getWakeup();

        // Shutdown hook (Cleanup)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            RestrictionManager.scheduler.shutdown();
        }));

        // Makes sure internet is reconnected on launch if it's daytime
        if(!RestrictionManager.isNight && RestrictionManager.isBetween(LocalTime.now(), wakeUpTime, bedtime)){
            LogColors.printInfo("isNight set to true");
            RestrictionManager.isNight = true;
        }
        LogColors.printPurple("Welcome to Fluffy Control version " + version + ", " + username + "!");

        Display display = new Display(gson);
        display.show();
        //SwingUtilities.invokeLater(() -> new Display(gson));
        RestrictionManager.restrictionSystem(gson);

    }
}
