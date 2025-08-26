package com.demo.property;

import com.demo.entity.ConfigMeta;
import com.demo.service.ConfigService;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.core.env.CompositePropertySource;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;

public class PropertySourcesProcessor implements EnvironmentAware, ApplicationContextAware, BeanFactoryPostProcessor, PriorityOrdered {

    private final static String CUSTOM_PROPERTY_SOURCE = "CustomPropertySource";
    private final static String CUSTOM_PROPERTY_SOURCES = "CustomPropertySources";

    private Environment environment;
    ApplicationContext applicationContext;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 处理 BeanFactory，在 Spring 应用启动过程中注入自定义属性源。
     *
     * @param beanFactory ConfigurableListableBeanFactory，
     *                    Spring BeanFactory 的一个接口，提供访问和操作 Spring 容器中所有 Bean 的能力。
     * @throws BeansException 如果处理过程中发生错误。
     */
    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        ConfigurableEnvironment ENV = (ConfigurableEnvironment) environment;
        // 检查是否已存在属性源，若存在则不重复添加
        if (ENV.getPropertySources().contains(CUSTOM_PROPERTY_SOURCES)) {
            return;
        }
        // 设置config-server远程服务的调用信息
        String app = ENV.getProperty("app", "app1");
        String env = ENV.getProperty("env", "dev");
        String ns = ENV.getProperty("ns", "public");
        String configServer = ENV.getProperty("configServer", "http://localhost:8129");

        // 使用获取到的配置创建配置服务和属性源
        ConfigMeta configMeta = new ConfigMeta(app, env, ns, configServer);

        // 创建配置中心实现类, 省去技术细节, 理解了下:
        // 1.启动时候 ConfigService 从 Repository拿配置,  同时 Repository 关联了 ConfigService 这个对象,.
        // 2.当 Repository 巡检发现配置变了, 在去改 ConfigService 里的 config.
        // 3.改完后, 最终再用EnvironmentChangeEvent 去刷新
        ConfigService configService = ConfigService.getDefault(applicationContext, configMeta);

        // 创建SpringPropertySource, 此时Spring就能识别我们自定义的配置了
        ConfigPropertySource propertySource = new ConfigPropertySource(CUSTOM_PROPERTY_SOURCE, configService);

        // 创建组合属性源并将属性源添加到其中
        CompositePropertySource composite = new CompositePropertySource(CUSTOM_PROPERTY_SOURCES);
        composite.addPropertySource(propertySource);

        // 将组合属性源添加到环境变量中，并确保其被最先访问
        ENV.getPropertySources().addFirst(composite);
    }

    /**
     * 获取Bean处理器的优先级，实现 PriorityOrdered 接口。
     *
     * @return int 返回处理器的优先级，值越小优先级越高。
     */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

}
