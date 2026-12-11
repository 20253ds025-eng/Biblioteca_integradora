package com.biblioteca.principal;

import com.biblioteca.principal.model.Autor;
import com.biblioteca.principal.model.Libro;
import com.biblioteca.principal.repository.AutorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * aquí arranca la app principal de la biblioteca
 */
@SpringBootApplication
public class PrincipalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrincipalApplication.class, args);
    }

    /**
     * mete unos datos de prueba si la base está vacía para que no salga todo en blanco
     */
    @Bean
    CommandLineRunner initData(AutorRepository autorRepository) {
        return args -> {
            if (autorRepository.count() == 0) {
                Autor a1 = new Autor("Gabriel García Márquez");
                a1.setLibros(List.of(
                        new Libro("Cien años de soledad", "LITERATURA", 2, a1),
                        new Libro("El amor en los tiempos del cólera", "GENERAL", 0, a1)
                ));

                Autor a2 = new Autor("Carl Sagan");
                a2.setLibros(List.of(
                        new Libro("Cosmos", "CIENCIAS", 3, a2),
                        new Libro("El mundo y sus demonios", "REFERENCIA", 1, a2),
                        new Libro("Un punto azul pálido", "INFANTIL", 0, a2)
                ));

                autorRepository.saveAll(List.of(a1, a2));
            }
        };
    }
}
