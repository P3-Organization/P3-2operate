package dk.aau.sw3.p32operate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class P32operateApplication {

    public static void main(String[] args) {
        SpringApplication.run(P32operateApplication.class, args);

    }

}
