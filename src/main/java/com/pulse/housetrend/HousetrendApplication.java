package com.pulse.housetrend;

import com.pulse.housetrend.rtms.RtmsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(RtmsProperties.class)
@SpringBootApplication
public class HousetrendApplication {

    public static void main(String[] args) {
        SpringApplication.run(HousetrendApplication.class, args);
    }

}
