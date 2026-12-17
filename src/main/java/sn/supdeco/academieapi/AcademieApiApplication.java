package sn.supdeco.academieapi;

import org.springframework.boot.SpringApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@EnableAsync
@SpringBootApplication
public class AcademieApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcademieApiApplication.class, args);
    }

}
