-- À exécuter une seule fois dans MySQL (MySQL Workbench, phpMyAdmin ou en ligne de commande) :
--   mysql -u root -p < sql/creer_base.sql
-- Crée la base et un utilisateur dédié. Les tables sont créées automatiquement
-- au démarrage de l'application (fichier src/main/resources/schema.sql).

CREATE DATABASE IF NOT EXISTS suivi_performance CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'suivi'@'localhost' IDENTIFIED BY 'suivi123';
GRANT ALL PRIVILEGES ON suivi_performance.* TO 'suivi'@'localhost';
FLUSH PRIVILEGES;

-- Ensuite, dans src/main/resources/application.properties :
--   spring.datasource.username=suivi
--   spring.datasource.password=suivi123
