package com.biblioteca.principal.repository;

import com.biblioteca.principal.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para la entidad Autor.
 */
public interface AutorRepository extends JpaRepository<Autor, Long> {
}
