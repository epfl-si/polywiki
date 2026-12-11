-- Migrate to utf8mb4 character set and collation for all tables and columns
-- Vibe-coded and vibe-validated. Takes a *huge* time to perform; consider
-- uncommenting the `startupProbe` stanza in `roles/wiki-openshift/tasks/tomcat.yml`
-- which was made for this purpose.
--
-- The session runs in lenient sql_mode on purpose: the repair WHEREs evaluate
-- the latin1 round-trip on every row, and rows with properly-stored accents
-- (é = 0xE9) are invalid UTF-8 when re-read — strict mode turns that into
-- ERROR 1300 and the migration dies. Lenient mode warns; the WHERE still
-- excludes those rows, and only wholly double-encoded cells reach the SET.

SET SESSION sql_mode = '';

ALTER TABLE `comment`      CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `maskedWiki`   CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `objectRole`   CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `page`         CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `pageArchive`  CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `roleEntry`    CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `subscription` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `wiki`         CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

UPDATE `comment` SET `userId` = CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userId`);
UPDATE `comment` SET `userLabel` = CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userLabel`);
UPDATE `comment` SET `footprint` = CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`footprint`);
UPDATE `comment` SET `content` = CONVERT(CAST(CONVERT(`content` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`content` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`content`);

UPDATE `maskedWiki` SET `userId` = CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userId`);
UPDATE `maskedWiki` SET `userLabel` = CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userLabel`);
UPDATE `maskedWiki` SET `footprint` = CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`footprint`);
UPDATE `maskedWiki` SET `wikiLabel` = CONVERT(CAST(CONVERT(`wikiLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`wikiLabel` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`wikiLabel`);

UPDATE `objectRole` SET `principalName` = CONVERT(CAST(CONVERT(`principalName` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`principalName` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`principalName`);
UPDATE `objectRole` SET `principalClassName` = CONVERT(CAST(CONVERT(`principalClassName` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`principalClassName` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`principalClassName`);
UPDATE `objectRole` SET `principalLabel` = CONVERT(CAST(CONVERT(`principalLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`principalLabel` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`principalLabel`);
UPDATE `objectRole` SET `businessObjectClassName` = CONVERT(CAST(CONVERT(`businessObjectClassName` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`businessObjectClassName` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`businessObjectClassName`);
UPDATE `objectRole` SET `role` = CONVERT(CAST(CONVERT(`role` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`role` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`role`);

UPDATE `page` SET `userId` = CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userId`);
UPDATE `page` SET `userLabel` = CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userLabel`);
UPDATE `page` SET `footprint` = CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`footprint`);
UPDATE `page` SET `name` = CONVERT(CAST(CONVERT(`name` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`name` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`name`);
UPDATE `page` SET `title` = CONVERT(CAST(CONVERT(`title` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`title` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`title`);
UPDATE `page` SET `content` = CONVERT(CAST(CONVERT(`content` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`content` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`content`);

UPDATE `pageArchive` SET `userId` = CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userId`);
UPDATE `pageArchive` SET `userLabel` = CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userLabel`);
UPDATE `pageArchive` SET `footprint` = CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`footprint`);
UPDATE `pageArchive` SET `action` = CONVERT(CAST(CONVERT(`action` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`action` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`action`);
UPDATE `pageArchive` SET `name` = CONVERT(CAST(CONVERT(`name` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`name` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`name`);
UPDATE `pageArchive` SET `title` = CONVERT(CAST(CONVERT(`title` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`title` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`title`);
UPDATE `pageArchive` SET `content` = CONVERT(CAST(CONVERT(`content` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`content` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`content`);

UPDATE `roleEntry` SET `role` = CONVERT(CAST(CONVERT(`role` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`role` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`role`);

UPDATE `subscription` SET `footprint` = CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`footprint`);
UPDATE `subscription` SET `email` = CONVERT(CAST(CONVERT(`email` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`email` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`email`);
UPDATE `subscription` SET `code` = CONVERT(CAST(CONVERT(`code` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`code` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`code`);

UPDATE `wiki` SET `userId` = CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userId`);
UPDATE `wiki` SET `userLabel` = CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`userLabel`);
UPDATE `wiki` SET `footprint` = CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`footprint`);
UPDATE `wiki` SET `name` = CONVERT(CAST(CONVERT(`name` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`name` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`name`);
UPDATE `wiki` SET `label` = CONVERT(CAST(CONVERT(`label` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`label` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`label`);
UPDATE `wiki` SET `description` = CONVERT(CAST(CONVERT(`description` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`description` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`description`);
UPDATE `wiki` SET `cssUrl` = CONVERT(CAST(CONVERT(`cssUrl` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`cssUrl` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`cssUrl`);
UPDATE `wiki` SET `baseUrl` = CONVERT(CAST(CONVERT(`baseUrl` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`baseUrl` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`baseUrl`);
UPDATE `wiki` SET `head` = CONVERT(CAST(CONVERT(`head` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`head` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`head`);
UPDATE `wiki` SET `footer` = CONVERT(CAST(CONVERT(`footer` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`footer` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`footer`);
UPDATE `wiki` SET `languages` = CONVERT(CAST(CONVERT(`languages` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`languages` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`languages`);
UPDATE `wiki` SET `contactEmail` = CONVERT(CAST(CONVERT(`contactEmail` USING latin1) AS BINARY) USING utf8mb4)
WHERE CHARACTER_LENGTH(CONVERT(CAST(CONVERT(`contactEmail` USING latin1) AS BINARY) USING utf8mb4)) < CHARACTER_LENGTH(`contactEmail`);

UPDATE `deletedPage` SET `userId` = CONVERT(CAST(CONVERT(`userId` USING latin1) AS BINARY) USING utf8mb4)
WHERE `userId` RLIKE '[ÃÂâÅ][€‚ƒ„…†‡ˆ‰Š‹ŒŽ‘’“”•–—˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿]' COLLATE utf8mb4_bin;
UPDATE `deletedPage` SET `userLabel` = CONVERT(CAST(CONVERT(`userLabel` USING latin1) AS BINARY) USING utf8mb4)
WHERE `userLabel` RLIKE '[ÃÂâÅ][€‚ƒ„…†‡ˆ‰Š‹ŒŽ‘’“”•–—˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿]' COLLATE utf8mb4_bin;
UPDATE `deletedPage` SET `footprint` = CONVERT(CAST(CONVERT(`footprint` USING latin1) AS BINARY) USING utf8mb4)
WHERE `footprint` RLIKE '[ÃÂâÅ][€‚ƒ„…†‡ˆ‰Š‹ŒŽ‘’“”•–—˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿]' COLLATE utf8mb4_bin;
UPDATE `deletedPage` SET `name` = CONVERT(CAST(CONVERT(`name` USING latin1) AS BINARY) USING utf8mb4)
WHERE `name` RLIKE '[ÃÂâÅ][€‚ƒ„…†‡ˆ‰Š‹ŒŽ‘’“”•–—˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿]' COLLATE utf8mb4_bin;
UPDATE `deletedPage` SET `title` = CONVERT(CAST(CONVERT(`title` USING latin1) AS BINARY) USING utf8mb4)
WHERE `title` RLIKE '[ÃÂâÅ][€‚ƒ„…†‡ˆ‰Š‹ŒŽ‘’“”•–—˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿]' COLLATE utf8mb4_bin;
UPDATE `deletedPage` SET `content` = CONVERT(CAST(CONVERT(`content` USING latin1) AS BINARY) USING utf8mb4)
WHERE `content` RLIKE '[ÃÂâÅ][€‚ƒ„…†‡ˆ‰Š‹ŒŽ‘’“”•–—˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿]' COLLATE utf8mb4_bin;
