package io.github.juansanpedroarron.store;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada: arranca el servidor web. */
@SpringBootApplication
public class StoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(StoreApplication.class, args);
        System.out.println();
        System.out.println(">>> La tienda está funcionando. Abrí http://localhost:8080 en el navegador.");
    }
}
