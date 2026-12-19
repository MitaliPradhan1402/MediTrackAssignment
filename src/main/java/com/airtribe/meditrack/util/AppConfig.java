package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;

/**
 * Application configuration.
 * <p>Lazy Singleton using double-checked locking.</p>
 */
public final class AppConfig {

    private static volatile AppConfig instance;

    private boolean loadData;
    private String dataDir = Constants.DATA_DIR;

    private AppConfig() {
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            synchronized (AppConfig.class) {
                if (instance == null) {
                    instance = new AppConfig();
                }
            }
        }
        return instance;
    }

    public boolean isLoadData() {
        return loadData;
    }

    public void setLoadData(boolean loadData) {
        this.loadData = loadData;
    }

    public String getDataDir() {
        return dataDir;
    }
}
