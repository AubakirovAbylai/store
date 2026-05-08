-- Скрипт для полной очистки базы данных
-- ВНИМАНИЕ: Это удалит ВСЕ данные!

-- Отключаем проверку внешних ключей для упрощения удаления
SET session_replication_role = 'replica';

-- Очистка таблиц в правильном порядке (от зависимых к основным)
TRUNCATE TABLE receipts RESTART IDENTITY CASCADE;
TRUNCATE TABLE sales RESTART IDENTITY CASCADE;
TRUNCATE TABLE items RESTART IDENTITY CASCADE;
TRUNCATE TABLE categories RESTART IDENTITY CASCADE;

-- Включаем проверку внешних ключей обратно
SET session_replication_role = 'origin';

-- Проверка что таблицы пусты
SELECT 'receipts' as table_name, COUNT(*) as count FROM receipts
UNION ALL
SELECT 'sales', COUNT(*) FROM sales
UNION ALL
SELECT 'items', COUNT(*) FROM items
UNION ALL
SELECT 'categories', COUNT(*) FROM categories;
