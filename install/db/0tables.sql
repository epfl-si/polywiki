-- MySQL dump 10.13  Distrib 5.1.73, for redhat-linux-gnu (x86_64)
--
-- Host: localhost    Database: polywiki
-- ------------------------------------------------------
-- Server version	5.1.73-log

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE polywiki;

USE polywiki;

--
-- Table structure for table `comment`
--

DROP TABLE IF EXISTS `comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `comment` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `pageId` int(11) DEFAULT NULL,
  `content` mediumtext,
  PRIMARY KEY (`id`),
  KEY `pageIdIndex` (`pageId`),
  KEY `wikiIdIndex` (`wikiId`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deletedPage`
--

DROP TABLE IF EXISTS `deletedPage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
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
  `content` mediumtext,
  `numComment` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `wikiIdIndex` (`wikiId`),
  KEY `pageIdIndex` (`pageId`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `maskedWiki`
--

DROP TABLE IF EXISTS `maskedWiki`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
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
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `objectRole`
--

DROP TABLE IF EXISTS `objectRole`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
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
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `page`
--

DROP TABLE IF EXISTS `page`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `page` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `content` mediumtext,
  `numComment` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `nameIndex` (`name`),
  KEY `wikiIdIndex` (`wikiId`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pageArchive`
--

DROP TABLE IF EXISTS `pageArchive`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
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
  `content` mediumtext,
  PRIMARY KEY (`id`),
  KEY `pageIdIndex` (`pageId`),
  KEY `wikiIdIndex` (`wikiId`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `roleEntry`
--

DROP TABLE IF EXISTS `roleEntry`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `roleEntry` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `userId` int(11) DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription`
--

DROP TABLE IF EXISTS `subscription`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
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
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `wiki`
--

DROP TABLE IF EXISTS `wiki`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `wiki` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `label` varchar(255) DEFAULT NULL,
  `description` text,
  `isPublic` tinyint(1) DEFAULT NULL,
  `cssUrl` varchar(255) DEFAULT NULL,
  `baseUrl` varchar(255) DEFAULT NULL,
  `head` text,
  `footer` text,
  `languages` text,
  `templateId` tinyint(4) DEFAULT '0',
  `themeId` tinyint(4) DEFAULT '0',
  `contactEmail` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `nameIndex` (`name`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2017-04-19 14:51:39
