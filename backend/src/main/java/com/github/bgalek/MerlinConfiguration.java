package com.github.bgalek;

import com.github.bgalek.levels.MerlinLevel;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.net.URI;
import java.util.List;

@Configuration
@EnableConfigurationProperties({MerlinConfiguration.MerlinConfigurationProperties.class})
class MerlinConfiguration {

    @Bean
    OpenRouterClient openRouterClient(MerlinConfigurationProperties properties) {
        return new OpenRouterClient(
                properties.openrouter.url,
                properties.openrouter.key,
                properties.openrouter.models.small,
                properties.openrouter.models.smart
        );
    }

    @Bean
    MerlinService merlinService(List<MerlinLevel> levels,
                                MerlinConfigurationProperties properties,
                                OpenRouterClient openRouterClient,
                                JdbcClient jdbcClient
    ) {
        MerlinLevelRepository merlinLevelRepository = new MerlinLevelRepository(levels);
        MerlinLeaderboardRepository merlinLeaderboardRepository = new MerlinLeaderboardRepository(jdbcClient);
        MerlinLogger merlinLogger = new MerlinLogger(jdbcClient);
        return new MerlinService(
                openRouterClient,
                merlinLevelRepository,
                merlinLeaderboardRepository,
                merlinLogger,
                properties.passwords
        );
    }

    @Bean
    @Profile("default")
    WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry corsRegistry) {
                corsRegistry.addMapping("/api").allowedOrigins("http://localhost:3000");
            }
        };
    }


    @ConfigurationProperties(prefix = "merlin")
    record MerlinConfigurationProperties(MerlinOpenRouterConfigurationProperties openrouter, List<String> passwords) {
        record MerlinOpenRouterConfigurationProperties(String key, URI url, Models models) {
            record Models(String small, String smart) {
            }
        }
    }
}
