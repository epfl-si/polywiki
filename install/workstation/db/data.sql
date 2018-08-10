-- MySQL dump 10.13  Distrib 5.7.23, for Linux (x86_64)
--
-- Host: localhost    Database: polywiki
-- ------------------------------------------------------
-- Server version	5.7.23-0ubuntu0.16.04.1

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

--
-- Dumping data for table `comment`
--

LOCK TABLES `comment` WRITE;
/*!40000 ALTER TABLE `comment` DISABLE KEYS */;
/*!40000 ALTER TABLE `comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `deletedPage`
--

LOCK TABLES `deletedPage` WRITE;
/*!40000 ALTER TABLE `deletedPage` DISABLE KEYS */;
/*!40000 ALTER TABLE `deletedPage` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `maskedWiki`
--

LOCK TABLES `maskedWiki` WRITE;
/*!40000 ALTER TABLE `maskedWiki` DISABLE KEYS */;
/*!40000 ALTER TABLE `maskedWiki` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `objectRole`
--

LOCK TABLES `objectRole` WRITE;
/*!40000 ALTER TABLE `objectRole` DISABLE KEYS */;
INSERT INTO `objectRole` VALUES (1,'157489','ch.epfl.kis.polywiki.model.LdapUser','Boatto Laurent',1,'ch.epfl.kis.polywiki.model.Wiki','administrator'),(2,'133134','ch.epfl.kis.polywiki.model.LdapUser','La Grenouille Kermit',1,'ch.epfl.kis.polywiki.model.Wiki','administrator');
/*!40000 ALTER TABLE `objectRole` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `page`
--

LOCK TABLES `page` WRITE;
/*!40000 ALTER TABLE `page` DISABLE KEYS */;
INSERT INTO `page` VALUES (1,'2018-08-10 10:24:05','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,'index','Home','',0);
/*!40000 ALTER TABLE `page` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pageArchive`
--

LOCK TABLES `pageArchive` WRITE;
/*!40000 ALTER TABLE `pageArchive` DISABLE KEYS */;
INSERT INTO `pageArchive` VALUES (1,'2018-08-10 10:24:05','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,1,1,'insert',0,'index','Home','');
/*!40000 ALTER TABLE `pageArchive` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `roleEntry`
--

LOCK TABLES `roleEntry` WRITE;
/*!40000 ALTER TABLE `roleEntry` DISABLE KEYS */;
/*!40000 ALTER TABLE `roleEntry` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `subscription`
--

LOCK TABLES `subscription` WRITE;
/*!40000 ALTER TABLE `subscription` DISABLE KEYS */;
/*!40000 ALTER TABLE `subscription` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `wiki`
--

LOCK TABLES `wiki` WRITE;
/*!40000 ALTER TABLE `wiki` DISABLE KEYS */;
INSERT INTO `wiki` VALUES (1,'2018-08-10 10:24:03','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)','test-selenium','Test selenium','Test selenium',0,NULL,NULL,NULL,NULL,NULL,2,5,NULL);
/*!40000 ALTER TABLE `wiki` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2018-08-10 10:31:25
