package uv.listi.ms_estacionamiento;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("uv.listi.ms_estacionamiento.repository")
public class MsEstacionamientoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsEstacionamientoApplication.class, args);
    }
}
