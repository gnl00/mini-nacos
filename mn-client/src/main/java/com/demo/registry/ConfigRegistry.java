package com.demo.registry;

import com.demo.property.PropertySourcesProcessor;
import com.demo.property.SpringValueProcessor;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

import java.util.Arrays;
import java.util.Optional;

/**
 * 实现ImportBeanDefinitionRegistrar接口的类，用于在 Spring 容器中注册BeanDefinition
 */
public class ConfigRegistry implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        // 注册 @ConfigurationProperties() 配置方式的注册中心处理器
        registerClass(registry, PropertySourcesProcessor.class);
        // 注册 @Value() 配置方式的注册中心处理器
        registerClass(registry, SpringValueProcessor.class);
    }

    private static void registerClass(BeanDefinitionRegistry registry, Class<?> aClass) {
        System.out.println("registry " + aClass.getName());
        // 判断PropertySourcesProcessor 是否已经注册Bean
        Optional<String> first = Arrays.stream(registry.getBeanDefinitionNames())
                .filter(x -> aClass.getName().equals(x))
                .findFirst();

        if (first.isPresent()) {
            System.out.println(aClass.getName() + " already registered");
            return;
        }

        // 注册PropertySourcesProcessor
        AbstractBeanDefinition beanDefinition =
                BeanDefinitionBuilder.genericBeanDefinition(aClass).getBeanDefinition();
        registry.registerBeanDefinition(aClass.getName(), beanDefinition);

        System.out.println("registered " + aClass.getName());
    }
}
