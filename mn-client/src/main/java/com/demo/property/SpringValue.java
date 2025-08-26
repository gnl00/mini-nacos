package com.demo.property;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.lang.reflect.Field;

/**
 * 由于EnvironmentChangeEvent应用事件只能动态修改@ConfigurationProperties相关的类属性，
 * 因此标记了@Value注解的类成员变量无法通过这种方式进行动态修改，只能通过反射的方式来修改
 */
@Data
@AllArgsConstructor
public class SpringValue {
    private Object bean;           // 配置关联的关联的 Bean 对象
    private String beanName;       // 配置关联的关联的 Bean 对象名称
    private String key;            // @Value配置的key
    private String placeholder;    // @Value配置的占位符
    private Field field;           // @Value配置的 Bean 成员
}
