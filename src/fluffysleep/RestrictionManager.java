package fluffysleep;

import com.google.gson.Gson;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.Duration;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static fluffysleep.Main.username;

/**
 * @author Sovren
 */
public class RestrictionManager {
    public static ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    public static boolean isNight = false;
    private static volatile boolean warningShown = false;
    private static final warnPopup warnPopup = new warnPopup();

    public static void restrictionSystem(Gson gson){
        int warnMinutes = 5; // Make this load from config: loadedConfig.getWarnMinutes()

        scheduler.scheduleAtFixedRate(() -> {
            LocalTime now = LocalTime.now();

            Config loadedConfig = Config.loadFile(gson, new File(Config.configFile),false);
            LocalTime bedtime = loadedConfig.getBedtime();
            LocalTime wakeUpTime = loadedConfig.getWakeup();
            LocalTime warnTime = bedtime.minusMinutes(warnMinutes);


            boolean isDayTime = isBetween(now, wakeUpTime, bedtime);
            boolean isWarningWindow = isBetween(now, warnTime, bedtime);

            // Create popup once entering the X-minute warning window
            if (isWarningWindow && !warningShown && !isNight) {
                warningShown = true;
                long secondsLeft = secondsUntil(now, bedtime); // <-- Used here
                SwingUtilities.invokeLater(() -> warnPopup.createWindow(gson, (int) secondsLeft));
            }

            // Nighttime. After 23:30 and before 8:00
            if (!isDayTime && !isNight) {
                isNight = true;
                warningShown = false;
                System.out.printf("%nGet to bed");
                // Turn off Ethernet
                NetworkController.turnOffNetwork(gson);
            }else if (isDayTime && isNight) {
                isNight = false;
                System.out.printf("%nGood morning, %s! ", username);
                // turn on Ethernet
                NetworkController.turnOnNetwork(gson);
            }
        }, 0,30, TimeUnit.SECONDS);
    }

    // TimerCheck Helper
    public static boolean isBetween(LocalTime now, LocalTime start, LocalTime end) {
        return !now.isBefore(start) && !now.isAfter(end);
    }

    // Time roll over Helper
    private static long secondsUntil(LocalTime now, LocalTime target) {
        long seconds = Duration.between(now, target).getSeconds();
        if (seconds < 0) {
            seconds += 24 * 3600; // Add 24 hours if target is after midnight
        }
        return seconds;
    }
}
