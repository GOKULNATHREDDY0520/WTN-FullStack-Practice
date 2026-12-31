package com.lab.eureka;
@org.springframework.boot.autoconfigure.SpringBootApplication
@org.springframework.cloud.netflix.eureka.server.EnableEurekaServer
public class EurekaApp {
    public static void main(String[] args) { org.springframework.boot.SpringApplication.run(EurekaApp.class, args); }
}
