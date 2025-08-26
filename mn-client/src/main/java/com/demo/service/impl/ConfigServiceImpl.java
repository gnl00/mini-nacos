package com.demo.service.impl;

import com.demo.service.ConfigService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.ApplicationContext;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 配置服务实现类，用于管理和提供配置信息
 * 使用Map<String, String> config存储客户端本地配置
 */
@Slf4j
@Data
@AllArgsConstructor
public class ConfigServiceImpl implements ConfigService {

    private ApplicationContext applicationContext;
    private Map<String, String> config;

    /**
     * 配置发生变化时的处理逻辑。
     * 更新配置信息，并发布环境变更事件。
     *
     * @param changeEvent 配置变更事件，包含新的配置信息。
     */
    @Override
    public void onChange(ChangeEvent changeEvent) {
        // 对比新旧值的变化
        Set<String> keys = getChangeKeys(config, changeEvent.config());
        if (keys.isEmpty()) {
            log.info("[ConfigServiceImpl] getChangeKeys return empty, ignore update.");
        }

        this.config = changeEvent.config();
        if (!config.isEmpty()) {
            /// 通过 spring-cloud-context 刷新配置
            log.info("[ConfigServiceImpl] fire an EnvironmentChangeEvent with keys:" + config.keySet());
            applicationContext.publishEvent(new EnvironmentChangeEvent(keys));
        }
    }

    /**
     * 计算配置变化的键集合。
     *
     * @param oldConfigs 旧配置信息。
     * @param newConfigs 新配置信息。
     * @return 发生变化的配置键集合。
     */
    private Set<String> getChangeKeys(Map<String, String> oldConfigs, Map<String, String> newConfigs) {
        if (oldConfigs.isEmpty()) return newConfigs.keySet();
        if (newConfigs.isEmpty()) return oldConfigs.keySet();
        // 比较新旧配置，找出变化的键
        Set<String> news = newConfigs.keySet().stream()
                .filter(key -> !newConfigs.get(key).equals(oldConfigs.get(key)))
                .collect(Collectors.toSet());
        oldConfigs.keySet().stream()
                .filter(key -> !newConfigs.containsKey(key))
                .forEach(news::add);
        return news;
    }

    /**
     * 获取所有配置属性的名称。
     *
     * @return 配置属性名称数组。
     */
    @Override
    public String[] getPropertyNames() {
        if (null == config) {
            return new String[]{};
        }
        return config.keySet().toArray(new String[0]);
    }

    /**
     * 根据属性名称获取对应的配置值。
     *
     * @param name 属性名称。
     * @return 对应的配置值，如果不存在则返回null。
     */
    @Override
    public String getProperty(String name) {
        return config.getOrDefault(name, null);
    }
}
