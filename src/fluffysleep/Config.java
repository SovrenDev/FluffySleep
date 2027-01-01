package fluffysleep;

import LogColors.LogColors;
import com.google.gson.Gson;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;

/**
 * date: 2026-09-26
 * @author Sovren
 */
public class Config {
    // Test config options may not be in final version
    private boolean autoStart;
    private LocalTime bedtime;
    private LocalTime wakeup;
    private String INTERFACE_TYPE; // or "eth0", "wlan0", etc. // Wi-Fi, Ethernet
    private String disabledInterface;
    private boolean warnWindow;
    private String warnWindowLocation;

    public Config(boolean autoStart, LocalTime bedtime, LocalTime wakeup, String INTERFACE_TYPE, String disabledInterface, boolean warnWindow, String warnWindowLocation) {
        this.autoStart = autoStart;
        this.bedtime = bedtime;
        this.wakeup = wakeup;
        this.INTERFACE_TYPE = INTERFACE_TYPE;
        this.disabledInterface = disabledInterface;
        this.warnWindow = warnWindow;
        this.warnWindowLocation = warnWindowLocation;
    }

    // Setters
    public void setAutoStart(boolean autoStart) { this.autoStart = autoStart; }

    public void setBedtime(LocalTime bedtime) {
        this.bedtime = bedtime;
    }

    public void setWakeup(LocalTime wakeup) {
        this.wakeup = wakeup;
    }

    public void setINTERFACE_TYPE(String INTERFACE_TYPE) {
        this.INTERFACE_TYPE = INTERFACE_TYPE;
    }

    public void setDisabledInterface(String disabledInterface) { this.disabledInterface = disabledInterface; }

    public void setWarnWindow(boolean warnWindow) { this.warnWindow = warnWindow; }

    public void setWarnWindowLocation(String warnWindowLocation) { this.warnWindowLocation = warnWindowLocation; }

    // Getters
    public boolean isAutoStart() { return autoStart; }

    public LocalTime getBedtime() {
        return bedtime;
    }

    public LocalTime getWakeup() {
        return wakeup;
    }

    public String getINTERFACE_TYPE() {
        return INTERFACE_TYPE;
    }

    public String getDisabledInterface() { return disabledInterface; }

    public boolean isWarnWindow() {return warnWindow; }

    public String getWarnWindowLocation() { return warnWindowLocation; }

    @Override
    public String toString() {
        return "AutoStart: " + autoStart + " bedtime: " + bedtime + " wakeup: " + wakeup + " INTERFACE_TYPE: " + INTERFACE_TYPE +
                " disabledInterface: " + disabledInterface + " warnWindow: " + warnWindow + " warnWindowLocation: " + warnWindowLocation;
    }

    public static String configFile = "config.json";

    public static Config loadFile(Gson gson, File fileName, boolean debug) {
        Config config = null;
        try (FileReader reader = new FileReader(fileName)) {
            config = gson.fromJson(reader, Config.class);
            if(debug) {
                LogColors.printSuccess("Successfully read config file");
                System.out.println("DEBUG: " + config);
            }
        } catch (IOException e) {
            System.err.println("Failed to read configuration file: " + e.getMessage());
        }
        return config;
    }

    public static void writeToFile(File fileName, String jsonOutput) {
        try (FileWriter file = new FileWriter(fileName)) {
            file.write(jsonOutput);
            LogColors.printSuccess("Successfully written JSON object to " + fileName);
        } catch (IOException e) {
            System.err.println("Failed to write JSON to file: " + e.getMessage());
        }
    }

    public static Config defaultConfig = new Config(
            false,
            LocalTime.of(23, 30),
            LocalTime.of(9, 0),
            "Ethernet",
            "",
            true,
            "TOP_LEFT"
    );

    // Check if config file exists and load file
    public static void doesConfigExist(String jsonOutput) {
        File fileName = new File(Config.configFile);
        if (fileName.isFile()) {
            LogColors.printInfo("Config file found. Loading configuration...");
        } else {
            // Write defaults
            LogColors.printWarn("Config file not found. Creating new one...");
            Config.writeToFile(fileName, jsonOutput);
        }
    }
}
