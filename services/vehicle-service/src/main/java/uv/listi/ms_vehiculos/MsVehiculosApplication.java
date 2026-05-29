package uv.listi.ms_vehiculos;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("uv.listi.ms_vehiculos.repository")
public class MsVehiculosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsVehiculosApplication.class, args);
    }
}
