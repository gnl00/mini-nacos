package com.demo.property;

import com.demo.service.ConfigService;
import org.springframework.core.env.EnumerablePropertySource;

/**
 * 该类是EnumerablePropertySource的子类，用于提供配置属性。
 * 它将ConfigService作为属性源，
 *    - 可以通过getPropertyNames()获取所有属性名，
 *    - 通过getProperty(String name)获取指定属性的值。
 */
public class ConfigPropertySource extends EnumerablePropertySource<ConfigService> {

    /**
     * 构造函数，初始化属性源。
     * 通过SpringPropertySource添加配置中心数据源, 这样Spring就能拿到我们写入的配置了
     *
     * @param name 属性源的名称。
     * @param source 提供配置属性的服务实例。
     */
    public ConfigPropertySource(String name, ConfigService source) {
        super(name, source);
    }

    @Override
    public String[] getPropertyNames() {
        return source.getPropertyNames();
    }

    @Override
    public Object getProperty(String name) {
        return source.getProperty(name);
    }
}
