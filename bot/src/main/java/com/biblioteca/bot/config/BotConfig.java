package com.biblioteca.bot.config;

import com.biblioteca.bot.service.BibliotecaBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * aquí se configura el bot y se agarra el token para que funcione
 */
@Configuration
public class BotConfig {

    private static final Logger log = LoggerFactory.getLogger(BotConfig.class);

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public TelegramBotsApi telegramBotsApi(BibliotecaBot bibliotecaBot) throws Exception {
        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(bibliotecaBot);
        return api;
    }

    /**
     * busca el token en token.txt si existe, y si no pues lo agarra de las variables
     */
    @Bean
    public String resolvedBotToken(@Value("${bot.token:}") String envToken) {
        Path tokenPath = Path.of("token.txt");
        if (Files.exists(tokenPath)) {
            try {
                String fileToken = Files.readString(tokenPath).trim();
                if (!fileToken.isEmpty()) {
                    return fileToken;
                }
            } catch (Exception ex) {
                log.error("Error leyendo token.txt: {}", ex.getMessage());
            }
        }
        return envToken;
    }
}
