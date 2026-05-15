package algebraic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"algebraic", "scb"})
@EntityScan(basePackages = "scb")
@EnableJpaRepositories(basePackages = "scb")
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
