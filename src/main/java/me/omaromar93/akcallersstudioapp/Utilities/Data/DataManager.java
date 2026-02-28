package me.omaromar93.akcallersstudioapp.Utilities.Data;

import java.io.File;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class DataManager {
    public static DataManager INSTANCE;
    public File folder;
    private final static List<Data> registeredData = new CopyOnWriteArrayList<>();


    public DataManager() {
        INSTANCE = this;
        final String appDataFolder;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            System.out.println("Detected Windows OS | Adding VIA Appdata Folder");
            String appData = System.getenv("APPDATA");
            appDataFolder = appData + File.separator + ".AKCallersSA";
        } else {
            System.out.println("Detected Other OS | Adding VIA USER Folder");
            String userHome = System.getProperty("user.home");
            appDataFolder = userHome + File.separator + ".AKCallersSA";
        }
        folder = new File(appDataFolder);
        if (!folder.exists()) {
            if (folder.mkdirs()) {
                System.out.println("AppData folder created successfully at: " + appDataFolder);
                return;
            }
            System.out.println("Failed to create AppData folder.");
        }
        System.out.println(folder.getAbsolutePath());
    }


    public Data getorCreate(final String file) {
        if (get(file) == null) {
            final Data temp = new Data(file);
            registeredData.add(temp);
            return temp;
        }
        return get(file);
    }

    public Data get(final String file) {
        for (final Data data : registeredData) {
            if (data.getName().equalsIgnoreCase(file))
                return data;
        }
        return null;
    }
}
