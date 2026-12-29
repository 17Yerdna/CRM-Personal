-- Aplanar etiquetas sin reconstruir la tabla.
-- SQLite no permite DROP COLUMN cuando la columna participa en una foreign key
-- definida en el CREATE TABLE original. La app ya no mapea ni usa padre_id;
-- dejar la columna nullable evita romper bases existentes migradas desde V1.
UPDATE etiquetas SET padre_id = NULL;
DROP INDEX IF EXISTS idx_etiquetas_padre_id;
