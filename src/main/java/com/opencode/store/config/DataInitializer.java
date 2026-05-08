package com.opencode.store.config;

import com.opencode.store.entity.Category;
import com.opencode.store.repository.ItemRepository;
import com.opencode.store.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initCategories(CategoryRepository categoryRepository,
                                            ItemRepository itemRepository) {
        return args -> {
            List<CategoryInfo> defaultCategories = List.of(
                new CategoryInfo("Продукты питания", "Общая категория продовольственных товаров"),
                new CategoryInfo("Молочные продукты", "Молоко, кефир, сыр, йогурты"),
                new CategoryInfo("Хлеб и выпечка", "Хлеб, булочки, лаваш, батоны"),
                new CategoryInfo("Мясо и колбасы", "Мясная продукция, колбасы, сосиски"),
                new CategoryInfo("Овощи и фрукты", "Свежие овощи, зелень, фрукты"),
                new CategoryInfo("Бакалея", "Сахар, соль, мука, масло и базовые продукты"),
                new CategoryInfo("Крупы и макароны", "Рис, гречка, овсянка, макаронные изделия"),
                new CategoryInfo("Сладости", "Конфеты, печенье, шоколад, вафли"),
                new CategoryInfo("Напитки", "Вода, соки, газировка, чай, кофе"),
                new CategoryInfo("Заморозка", "Замороженные продукты и полуфабрикаты"),
                new CategoryInfo("Консервы", "Овощные, мясные, рыбные консервы"),
                new CategoryInfo("Снеки", "Чипсы, сухарики, орехи"),
                new CategoryInfo("Детское питание", "Смеси, пюре, каши для детей")
            );

            Set<String> allowedCategoryNames = defaultCategories.stream()
                    .map(CategoryInfo::name)
                    .collect(java.util.stream.Collectors.toSet());

            int removedCount = 0;
            for (Category category : categoryRepository.findAll()) {
                if (allowedCategoryNames.contains(category.getName())) {
                    continue;
                }
                long itemsCount = itemRepository.countByCategoryId(category.getId());
                if (itemsCount == 0) {
                    categoryRepository.delete(category);
                    removedCount++;
                    logger.info("Удалена непищевая категория: {}", category.getName());
                }
            }

            int addedCount = 0;
            for (CategoryInfo info : defaultCategories) {
                if (!categoryRepository.existsByName(info.name)) {
                    Category category = new Category();
                    category.setName(info.name);
                    category.setDescription(info.description);
                    categoryRepository.save(category);
                    addedCount++;
                    logger.info("Добавлена категория: {}", info.name);
                }
            }

            if (addedCount > 0 || removedCount > 0) {
                logger.info("Инициализация категорий завершена. Добавлено {}, удалено {}.", addedCount, removedCount);
            } else {
                logger.info("Категории уже синхронизированы. Изменения не требуются.");
            }
        };
    }

    private record CategoryInfo(String name, String description) {}
}
