package me.omaromar93.akcallersstudioapp.Utilities.Data;

import java.io.*;
import java.util.Arrays;
import java.util.Properties;

public final class Data {

    private static final File folder = DataManager.INSTANCE.folder;
    private static final Properties prop = new Properties();
    final String path;
    private final String name;


    public Data(final String name) {
        this.name = name;
        path = folder.getPath() + File.separator + name + ".properties";
        final File f = new File(path);
        if (!f.exists()) {
            try {
                if (f.createNewFile()) {
                    System.out.printf("Created %s.properties file\n", name);
                }
            } catch (final IOException e) {
                throw new RuntimeException(e);
            }
        }
        try {
            final FileInputStream input = new FileInputStream(path);
            prop.load(input);
            System.out.printf("Loaded %s's properties\n", name);
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getName() {
        return name;
    }

    public File getFolder() {
        return folder;
    }

    public void set(final String key, final String value) {
        prop.setProperty(key,value);
        try {
            prop.store(new FileOutputStream(path), null);
        } catch (final IOException ex) {
            System.err.println(Arrays.toString(ex.getStackTrace()));
        }
    }

    public String get(final String key) {
        return prop.getProperty(key);
    }

}