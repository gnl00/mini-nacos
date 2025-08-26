package com.demo;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "mn-config")
public class DemoConfig {
    private String a;
    private String b;
    private String c;
}
