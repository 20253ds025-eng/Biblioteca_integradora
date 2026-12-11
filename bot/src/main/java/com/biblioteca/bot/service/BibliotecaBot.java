package com.biblioteca.bot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;
import java.util.Map;

/**
 * el bot de telegram que platica con el usuario y le pide los datos a la otra app
 */
@Component
public class BibliotecaBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(BibliotecaBot.class);

    private final String botUsername;
    private final String principalUrl;
    private final String basicUser;
    private final String basicPass;
    private final RestTemplate restTemplate;

    public BibliotecaBot(
            String resolvedBotToken,
            @Value("${bot.username}") String botUsername,
            @Value("${principal.url}") String principalUrl,
            @Value("${principal.user}") String basicUser,
            @Value("${principal.pass}") String basicPass,
            RestTemplate restTemplate) {
        super(resolvedBotToken);
        this.botUsername = botUsername;
        this.principalUrl = principalUrl;
        this.basicUser = basicUser;
        this.basicPass = basicPass;
        this.restTemplate = restTemplate;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    /**
     * cada que alguien escribe algo en el chat pasa por aquí; si truena algo manda aviso
     */
    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        Long chatId = update.getMessage().getChatId();
        String texto = update.getMessage().getText().trim();

        try {
            String respuesta = procesarComando(texto);
            enviarMensaje(chatId, respuesta);
        } catch (Exception ex) {
            log.error("Error procesando comando '{}': {}", texto, ex.getMessage(), ex);
            enviarMensaje(chatId, "⚠️ El servicio no responde, intenta más tarde.");
        }
    }

    private String procesarComando(String texto) {
        if (texto.equals("/start") || texto.equals("/help")) {
            return """
                    📚 *Bot Biblioteca*
                    /listar — Lista todos los libros
                    /buscar <id> — Busca un libro por ID
                    /autores — Lista autores y sus libros
                    /agregar <titulo>|<seccion>|<diasAtraso>|<autorId> — Crea un libro""";
        }

        if (texto.equals("/listar")) {
            return listarLibros();
        }

        if (texto.startsWith("/buscar ")) {
            String[] partes = texto.split(" ", 2);
            return buscarLibro(partes[1].trim());
        }

        if (texto.equals("/autores")) {
            return listarAutores();
        }

        if (texto.startsWith("/agregar ")) {
            String[] partes = texto.split(" ", 2);
            return agregarLibro(partes[1].trim());
        }

        return "❓ Comando no reconocido. Usa /help para ver las opciones.";
    }

    private String listarLibros() {
        ResponseEntity<List<Map<String, Object>>> resp = restTemplate.exchange(
                principalUrl + "/api/libros",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        List<Map<String, Object>> libros = resp.getBody();
        if (libros == null || libros.isEmpty()) {
            return "📭 No hay libros registrados.";
        }
        StringBuilder sb = new StringBuilder();
        for (Map<String, Object> l : libros) {
            String multa = l.get("multaPorDia") != null ? "$" + l.get("multaPorDia") + "/día" : "N/D";
            sb.append(String.format("#%s · %s — %s · multa: %s%n",
                    l.get("id"), l.get("titulo"), l.get("seccion"), multa));
        }
        return sb.toString().trim();
    }

    private String buscarLibro(String id) {
        try {
            ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                    principalUrl + "/api/libros/" + id,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );
            Map<String, Object> l = resp.getBody();
            if (l == null) {
                return "❌ No existe el libro #" + id;
            }
            String multa = l.get("multaPorDia") != null ? "$" + l.get("multaPorDia") + "/día" : "N/D";
            return String.format("#%s · %s — %s · Autor: %s · multa: %s",
                    l.get("id"), l.get("titulo"), l.get("seccion"), l.get("autorNombre"), multa);
        } catch (HttpClientErrorException.NotFound ex) {
            return "❌ No existe el libro #" + id;
        }
    }

    @SuppressWarnings("unchecked")
    private String listarAutores() {
        ResponseEntity<List<Map<String, Object>>> resp = restTemplate.exchange(
                principalUrl + "/api/autores",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        List<Map<String, Object>> autores = resp.getBody();
        if (autores == null || autores.isEmpty()) {
            return "📭 No hay autores registrados.";
        }
        StringBuilder sb = new StringBuilder();
        for (Map<String, Object> a : autores) {
            sb.append("👤 ").append(a.get("nombre")).append(" (ID: ").append(a.get("id")).append(")\n");
            List<Map<String, Object>> libros = (List<Map<String, Object>>) a.get("libros");
            if (libros != null) {
                for (Map<String, Object> l : libros) {
                    sb.append("   • #").append(l.get("id")).append(" ").append(l.get("titulo"))
                            .append(" [").append(l.get("seccion")).append("]\n");
                }
            }
        }
        return sb.toString().trim();
    }

    private String agregarLibro(String payload) {
        String[] campos = payload.split("\\|");
        if (campos.length != 4) {
            return "⚠️ Formato inválido. Usa: /agregar <titulo>|<seccion>|<diasAtraso>|<autorId>";
        }

        Map<String, Object> body = Map.of(
                "titulo", campos[0].trim(),
                "seccion", campos[1].trim(),
                "diasAtraso", Integer.parseInt(campos[2].trim()),
                "autorId", Long.parseLong(campos[3].trim())
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth(basicUser, basicPass);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                principalUrl + "/api/libros",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<>() {}
        );

        Map<String, Object> creado = resp.getBody();
        return "✅ Libro creado con id #" + (creado != null ? creado.get("id") : "?");
    }

    private void enviarMensaje(Long chatId, String texto) {
        try {
            execute(new SendMessage(chatId.toString(), texto));
        } catch (Exception ex) {
            log.error("Error enviando mensaje a Telegram: {}", ex.getMessage());
        }
    }
}
