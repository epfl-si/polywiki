-- Schema hygiene, 2026-12-09: drop old, unused stuff

ALTER TABLE `comment` DROP INDEX IF EXISTS `wikiIdIndex`, DROP COLUMN IF EXISTS `wikiId__TODELETE_202611`;

DROP TABLE IF EXISTS `_placeholder`;
