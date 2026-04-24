package com.banking.pattern.singleton;

import java.util.HashMap;
import java.util.Map;

public class BankConfigManager {

    private static BankConfigManager instance;
    private final Map<String, String> properties = new HashMap<>();

    private BankConfigManager() {}

    public static BankConfigManager getInstance() {
        if (instance == null) {
            instance = new BankConfigManager();
        }
        return instance;
    }

    public void setProperty(String key, String value) {
        properties.put(key, value);
    }

    public String getProperty(String key) {
        return properties.get(key);
    }
}