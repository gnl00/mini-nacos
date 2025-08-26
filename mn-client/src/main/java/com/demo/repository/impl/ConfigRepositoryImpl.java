package com.demo.repository.impl;

import com.alibaba.fastjson2.TypeReference;
import com.demo.entity.ConfigMeta;
import com.demo.entity.Configs;
import com.demo.listener.ConfigChangeListener;
import com.demo.repository.ConfigRepository;
import com.demo.util.HttpUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class ConfigRepositoryImpl implements ConfigRepository {

    // 当前配置实例的元数据信息, 列: 应用,环境,命名空间,配置服务信息
    ConfigMeta meta;
    // 存储配置的版本信息
    Map<String, Long> versionMap = new HashMap<>();
    // 存储配置数据
    Map<String, Map<String, String>> configMap = new HashMap<>();
    // 定时任务执行器
    // 配置变更监听器列表
    List<ConfigChangeListener> listeners = new ArrayList<>();

    public ConfigRepositoryImpl(ConfigMeta meta) {
        this.meta = meta;
        new Thread(this::heartbeat).start();
    }

    /**
     * 添加配置变更监听器。
     *
     * @param listener 配置变更监听器实例。
     */
    @Override
    public void addListener(ConfigChangeListener listener) {
        listeners.add(listener);
    }

    /**
     * 获取所有配置, 第一次初始化时, 通过Config-Server获取
     *
     * @return 返回当前配置的数据映射表。
     */
    @Override
    public Map<String, String> getConfig() {
        String key = meta.genKey();
        if (configMap.containsKey(key)) {
            return configMap.get(key);
        }
        return findAll();
    }

    /**
     * 获取所有配置, 通过Config-Server获取
     *
     * @return 返回从配置服务器获取到的配置数据映射表。
     */
    private @NotNull Map<String, String> findAll() {
        String listPath = meta.listPath();
        System.out.println("[ConfigRepositoryImpl] list all configs from config server.");
        List<Configs> configs = HttpUtils.httpGet(listPath, new TypeReference<>() {});
        Map<String, String> resultMap = new HashMap<>();
        configs.forEach(c -> resultMap.put(c.getPkey(), c.getPval()));
        return resultMap;
    }

    /**
     * 心跳检测任务, 通过Config-Server获取配置的版本号，用于检测配置版本是否有更新。
     */
    private void heartbeat() {
        while (true) {
            try {
                // 通过请求Config-Server获取配置版本号
                String versionPath = meta.versionPath();
                Long version = HttpUtils.httpGet(versionPath, new TypeReference<>() {});
                // 检查是否有配置更新
                String key = meta.genKey();
                Long oldVersion = versionMap.getOrDefault(key, -1L);
                if (version > oldVersion) {
                    System.out.println("[ConfigRepositoryImpl] current=" + version + ", old=" + oldVersion);
                    System.out.println("[ConfigRepositoryImpl] need update new configs.");
                    versionMap.put(key, version);

                    Map<String, String> newConfigs = findAll();
                    configMap.put(key, newConfigs);
                    // 通知所有监听器配置发生了变更
                    System.out.println("[ConfigRepositoryImpl] fire an EnvironmentChangeEvent with keys:" + newConfigs.keySet());
                    listeners.forEach(listener ->
                            listener.onChange(new ConfigChangeListener.ChangeEvent(meta, newConfigs)));
                }
            } catch (Exception e) {
                System.out.println("[ConfigRepositoryImpl] loop request new configs.");
            }
            try {
                TimeUnit.SECONDS.sleep(3);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
