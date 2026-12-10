-- Polywiki schema baseline.
--
-- Synthesized 2026-12-09 from the production schema.

CREATE TABLE `_placeholder` (
  `id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE `comment` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId__TODELETE_202611` int(11) DEFAULT NULL,
  `pageId` int(11) DEFAULT NULL,
  `content` mediumtext DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `pageIdIndex` (`pageId`),
  KEY `wikiIdIndex` (`wikiId__TODELETE_202611`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


CREATE TABLE `deletedPage` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `pageId` int(11) DEFAULT NULL,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `content` mediumtext DEFAULT NULL,
  `numComment` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `wikiIdIndex` (`wikiId`),
  KEY `pageIdIndex` (`pageId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci;


CREATE TABLE `maskedWiki` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `wikiLabel` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `userIdIndex` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


CREATE TABLE `objectRole` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `principalName` varchar(255) DEFAULT NULL,
  `principalClassName` varchar(255) DEFAULT NULL,
  `principalLabel` varchar(255) DEFAULT NULL,
  `businessObjectId` int(11) DEFAULT NULL,
  `businessObjectClassName` varchar(255) DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `principalClassNameIndex` (`principalClassName`),
  KEY `principalNameIndex` (`principalName`),
  KEY `businessObjectClassNameIndex` (`businessObjectClassName`),
  KEY `businessObjectIdIndex` (`businessObjectId`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


CREATE TABLE `page` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `content` mediumtext DEFAULT NULL,
  `numComment` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `nameIndex` (`name`),
  KEY `wikiIdIndex` (`wikiId`),
  FULLTEXT KEY `title` (`title`,`content`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


CREATE TABLE `pageArchive` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `pageId` int(11) DEFAULT NULL,
  `version` int(11) DEFAULT NULL,
  `action` varchar(255) DEFAULT NULL,
  `previousId` int(11) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `content` mediumtext DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `pageIdIndex` (`pageId`),
  KEY `wikiIdIndex` (`wikiId`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


CREATE TABLE `roleEntry` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `userId` int(11) DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


CREATE TABLE `subscription` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `pageId` int(11) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `code` varchar(8) DEFAULT NULL,
  `confirmed` tinyint(1) DEFAULT NULL,
  `comments` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `pageIdIndex` (`pageId`),
  KEY `wikiIdIndex` (`wikiId`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


CREATE TABLE `wiki` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `label` varchar(255) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `isPublic` tinyint(1) DEFAULT NULL,
  `cssUrl` varchar(255) DEFAULT NULL,
  `baseUrl` varchar(255) DEFAULT NULL,
  `head` text DEFAULT NULL,
  `footer` text DEFAULT NULL,
  `languages` text DEFAULT NULL,
  `templateId` tinyint(4) DEFAULT 0,
  `themeId` tinyint(4) DEFAULT 0,
  `contactEmail` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `nameIndex` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
