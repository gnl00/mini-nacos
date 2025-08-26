package com.demo.repository;

import com.demo.entity.ConfigMeta;
import com.demo.listener.ConfigChangeListener;
import com.demo.repository.impl.ConfigRepositoryImpl;

import java.util.Map;

public interface ConfigRepository {

    static ConfigRepository getDefault(ConfigMeta meta) {
        return new ConfigRepositoryImpl(meta);
    }

    Map<String, String> getConfig();

    void addListener(ConfigChangeListener listener);

}
