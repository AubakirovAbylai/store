package com.opencode.store.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@Profile("reset") // Активируется только при профиле "reset"
public class DatabaseResetRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseResetRunner.class);

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    public CommandLineRunner resetDatabase(JdbcTemplate jdbcTemplate) {
        return args -> {
            logger.warn("⚠️  ЗАПУСК ОЧИСТКИ БАЗЫ ДАННЫХ!");
            logger.warn("⚠️  ВСЕ ДАННЫЕ БУДУТ УДАЛЕНЫ!");
            
            try {
                // Отключаем проверку внешних ключей
                jdbcTemplate.execute("SET session_replication_role = 'replica'");

                jdbcTemplate.execute("TRUNCATE TABLE sale_items RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица sale_items очищена");
                
                // Очистка таблиц
                jdbcTemplate.execute("TRUNCATE TABLE write_offs RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица write_offs очищена");

                jdbcTemplate.execute("TRUNCATE TABLE receipts RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица receipts очищена");
                
                jdbcTemplate.execute("TRUNCATE TABLE sales RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица sales очищена");
                
                jdbcTemplate.execute("TRUNCATE TABLE items RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица items очищена");
                
                jdbcTemplate.execute("TRUNCATE TABLE categories RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица categories очищена");

                jdbcTemplate.execute("TRUNCATE TABLE app_users RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица app_users очищена");

                jdbcTemplate.execute("TRUNCATE TABLE store_subscriptions RESTART IDENTITY CASCADE");
                logger.info("✓ Таблица store_subscriptions очищена");
                
                // Включаем проверку внешних ключей
                jdbcTemplate.execute("SET session_replication_role = 'origin'");
                
                logger.info("✅ БАЗА ДАННЫХ ПОЛНОСТЬЮ ОЧИЩЕНА!");
                logger.info("При следующем запуске категории будут созданы автоматически.");
                
            } catch (Exception e) {
                logger.error("❌ Ошибка при очистке базы данных: {}", e.getMessage());
                throw e;
            }
        };
    }
}
