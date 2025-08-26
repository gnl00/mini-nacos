package com.demo.service;

import com.demo.entity.ConfigMeta;
import com.demo.listener.ConfigChangeListener;
import com.demo.repository.ConfigRepository;
import com.demo.service.impl.ConfigServiceImpl;
import org.springframework.context.ApplicationContext;

import java.util.Map;

/**
 * 配置服务接口，用于管理和提供配置信息。
 * 实现 ConfigChangeListener 接口，用于监听配置的变更。
 */
public interface ConfigService extends ConfigChangeListener {

    /**
     * 获取默认配置服务实例。
     *
     * @param applicationContext 应用上下文，用于获取应用相关资源。
     * @param meta 配置元数据，描述配置的来源和其它必要信息。
     * @return 返回配置服务实例。
     */
    static ConfigService getDefault(ApplicationContext applicationContext, ConfigMeta meta) {
        ConfigRepository repository = ConfigRepository.getDefault(meta);
        // 从配置中心server,获取配置
        Map<String, String> config = repository.getConfig();
        ConfigService configService = new ConfigServiceImpl(applicationContext, config);
        repository.addListener(configService);
        return configService;
    }

    /**
     * 获取所有配置属性的名称。
     *
     * @return 返回配置属性名称数组。
     */
    String[] getPropertyNames();

    /**
     * 根据属性名称获取属性值
     *
     * @param name 属性名称。
     * @return 返回属性值，如果不存在，则返回null。
     */
    String getProperty(String name);

}
