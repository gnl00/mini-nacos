package com.demo.listener;

import com.demo.entity.ConfigMeta;

import java.util.Map;

@FunctionalInterface
public interface ConfigChangeListener {

    /**
     * 配置发生变化时的回调方法。
     *
     * @param changeEvent 包含配置元数据和新配置信息的事件对象。
     *                    - meta: 配置的元数据，描述了配置的相关信息。
     *                    - config: 新的配置信息，以键值对的形式存储。
     */
    void onChange(ChangeEvent changeEvent);

    record ChangeEvent(ConfigMeta meta, Map<String, String> config) {}
}
