-- Проверяем структуру таблицы
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'receipts' 
ORDER BY ordinal_position;

-- Добавляем колонку markup_percentage если её нет
DO $$ 
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns 
                   WHERE table_name = 'receipts' AND column_name = 'markup_percentage') THEN
        ALTER TABLE receipts ADD COLUMN markup_percentage INTEGER DEFAULT 0;
        RAISE NOTICE 'Колонка markup_percentage добавлена в таблицу receipts';
    ELSE
        RAISE NOTICE 'Колонка markup_percentage уже существует в таблице receipts';
    END IF;
END $$;

-- Проверяем после добавления
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'receipts' 
ORDER BY ordinal_position;