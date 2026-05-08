-- Создание таблицы categories если её нет
CREATE TABLE IF NOT EXISTS categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Создание индекса для имени категории
CREATE INDEX IF NOT EXISTS idx_categories_name ON categories(name);

-- Добавление колонки category_id в items если её нет
ALTER TABLE items ADD COLUMN IF NOT EXISTS category_id BIGINT;

-- Создание внешнего ключа если его нет
DO $$ 
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints 
                   WHERE constraint_name = 'fk_items_category_id' AND table_name = 'items') THEN
        ALTER TABLE items 
        ADD CONSTRAINT fk_items_category_id 
        FOREIGN KEY (category_id) REFERENCES categories(id);
    END IF;
END $$;

-- Создание индекса для category_id если его нет
CREATE INDEX IF NOT EXISTS idx_items_category_id ON items(category_id);

-- Добавление некоторых стандартных категорий если их нет
INSERT INTO categories (name, description) VALUES
('Продукты питания', 'Пищевые продукты'),
('Напитки', 'Напитки и жидкости'),
('Хозтовары', 'Хозяйственные товары'),
('Канцелярия', 'Канцелярские принадлежности'),
('Бытовая техника', 'Техника для дома'),
('Одежда', 'Одежда и аксессуары'),
('Обувь', 'Обувь'),
('Электроника', 'Электронные устройства'),
('Строительные материалы', 'Материалы для строительства и ремонта'),
('Спорттовары', 'Спортивные товары и инвентарь')
ON CONFLICT (name) DO NOTHING;

-- Проверка текущей структуры
SELECT 
    table_name, 
    column_name, 
    data_type, 
    is_nullable
FROM information_schema.columns 
WHERE table_name IN ('categories', 'items')
ORDER BY table_name, ordinal_position;