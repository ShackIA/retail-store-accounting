-- Разрешения одного ресурса могут иметь разные операции (например, API READ и API WRITE).
-- Удаляем устаревшие уникальные ограничения только на колонку permission.
DO $$
DECLARE
    constraint_name TEXT;
BEGIN
    FOR constraint_name IN
        SELECT constraint_row.conname
        FROM pg_constraint AS constraint_row
        JOIN pg_class AS table_row ON table_row.oid = constraint_row.conrelid
        JOIN pg_namespace AS schema_row ON schema_row.oid = table_row.relnamespace
        JOIN pg_attribute AS column_row
            ON column_row.attrelid = table_row.oid
            AND column_row.attname = 'permission'
        WHERE table_row.relname = 'permissions'
            AND schema_row.nspname = current_schema()
            AND constraint_row.contype = 'u'
            AND constraint_row.conkey = ARRAY[column_row.attnum]::SMALLINT[]
    LOOP
        EXECUTE format('ALTER TABLE permissions DROP CONSTRAINT %I', constraint_name);
    END LOOP;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint AS constraint_row
        JOIN pg_class AS table_row ON table_row.oid = constraint_row.conrelid
        JOIN pg_namespace AS schema_row ON schema_row.oid = table_row.relnamespace
        WHERE table_row.relname = 'permissions'
            AND schema_row.nspname = current_schema()
            AND constraint_row.contype = 'u'
            AND (
                SELECT array_agg(column_row.attname::TEXT ORDER BY column_row.attname::TEXT)
                FROM unnest(constraint_row.conkey) AS key_column(attnum)
                JOIN pg_attribute AS column_row
                    ON column_row.attrelid = table_row.oid
                    AND column_row.attnum = key_column.attnum
            ) = ARRAY['operation', 'permission']::TEXT[]
    ) THEN
        ALTER TABLE permissions
            ADD CONSTRAINT uk_permissions_permission_operation UNIQUE (permission, operation);
    END IF;
END $$;
