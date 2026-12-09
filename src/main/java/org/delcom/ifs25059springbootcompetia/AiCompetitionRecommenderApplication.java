package org.delcom.ifs25059springbootcompetia;

import org.delcom.ifs25059springbootcompetia.config.DotEnv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiCompetitionRecommenderApplication {
    public static void main(String[] args) {
        DotEnv.load();
        SpringApplication.run(AiCompetitionRecommenderApplication.class, args);
    }
}
