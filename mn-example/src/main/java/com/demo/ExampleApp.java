package com.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@EnableConfigCenter
@EnableConfigurationProperties({DemoConfig.class})
@SpringBootApplication
public class ExampleApp {

    @Value("${mn-config.a:213213}")
    private String a;

    @Value("${mn-config.b}")
    private String b;

    @Value("${mn-config.c}")
    private String c;

    @Autowired
    private DemoConfig demoConfig;

    @Autowired
    Environment environment;

    public static void main(String[] args) {
        SpringApplication.run(ExampleApp.class, args);
    }

    @GetMapping("/")
    public String demo() {
        return "mn-config.a = " + a + ", \n" +
                "mn-config.b = " + b + ", \n" +
                "mn-config.c = " + c + ", \n" +
                "mn-config.demo.a = " + demoConfig.getA() + ", \n" +
                "mn-config.demo.b = " + demoConfig.getB() + ", \n" +
                "mn-config.demo.c = " + demoConfig.getC() + ", \n";
    }

    @Bean
    ApplicationRunner applicationRunner() {
        System.out.println("===> " + Arrays.toString(environment.getActiveProfiles()));
        return args -> {
            System.out.println(a);
            System.out.println(demoConfig.getA());
        };
    }
    
}
