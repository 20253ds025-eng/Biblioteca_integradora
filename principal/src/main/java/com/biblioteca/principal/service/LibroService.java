package com.biblioteca.principal.service;

import com.biblioteca.principal.client.MultaClient;
import com.biblioteca.principal.dto.AutorConLibrosResponse;
import com.biblioteca.principal.dto.LibroRequest;
import com.biblioteca.principal.dto.LibroResponse;
import com.biblioteca.principal.model.Autor;
import com.biblioteca.principal.model.Libro;
import com.biblioteca.principal.repository.AutorRepository;
import com.biblioteca.principal.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * aquí está la lógica para buscar, listar y guardar libros y autores
 */
@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final MultaClient multaClient;

    public LibroService(LibroRepository libroRepository, AutorRepository autorRepository, MultaClient multaClient) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.multaClient = multaClient;
    }

    @Transactional(readOnly = true)
    public List<LibroResponse> listarLibros() {
        return libroRepository.findAll().stream()
                .map(this::mapearLibroResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LibroResponse obtenerLibro(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Libro no encontrado con id: " + id));
        return mapearLibroResponse(libro);
    }

    @Transactional(readOnly = true)
    public List<AutorConLibrosResponse> listarAutores() {
        return autorRepository.findAll().stream()
                .map(this::mapearAutorConLibros)
                .toList();
    }

    @Transactional(readOnly = true)
    public AutorConLibrosResponse obtenerLibrosPorAutor(Long autorId) {
        Autor autor = autorRepository.findById(autorId)
                .orElseThrow(() -> new NoSuchElementException("Autor no encontrado con id: " + autorId));
        return mapearAutorConLibros(autor);
    }

    @Transactional
    public LibroResponse crearLibro(LibroRequest request) {
        Autor autor = autorRepository.findById(request.autorId())
                .orElseThrow(() -> new NoSuchElementException("Autor no encontrado con id: " + request.autorId()));
        Libro libro = new Libro(request.titulo(), request.seccion(), request.diasAtraso(), autor);
        Libro guardado = libroRepository.save(libro);
        return mapearLibroResponse(guardado);
    }

    /**
     * arma la respuesta del libro y le pega la multa que nos pasó la otra app
     */
    private LibroResponse mapearLibroResponse(Libro libro) {
        int dias = libro.getDiasAtraso() != null ? libro.getDiasAtraso() : 0;
        Integer multaPorDia = multaClient.obtenerMultaPorDia(libro.getSeccion(), dias);
        return new LibroResponse(
                libro.getId(),
                libro.getTitulo(),
                libro.getSeccion(),
                dias,
                libro.getAutor().getNombre(),
                multaPorDia
        );
    }

    private AutorConLibrosResponse mapearAutorConLibros(Autor autor) {
        List<LibroResponse> libros = autor.getLibros().stream()
                .map(this::mapearLibroResponse)
                .toList();
        return new AutorConLibrosResponse(autor.getId(), autor.getNombre(), libros);
    }
}
