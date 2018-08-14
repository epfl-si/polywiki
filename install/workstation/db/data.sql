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

use polywiki;

--
-- Dumping data for table `comment`
--

LOCK TABLES `comment` WRITE;
/*!40000 ALTER TABLE `comment` DISABLE KEYS */;
INSERT INTO `comment` VALUES (1,'2018-08-14 10:37:34','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,1,'This is a comment');
/*!40000 ALTER TABLE `comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `deletedPage`
--

LOCK TABLES `deletedPage` WRITE;
/*!40000 ALTER TABLE `deletedPage` DISABLE KEYS */;
INSERT INTO `deletedPage` VALUES (1,3,'2018-08-14 10:38:34','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,'to-delete','To delete','<p>\r\n  To delete\r\n</p>',0);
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
INSERT INTO `objectRole` VALUES (1,'157489','ch.epfl.kis.polywiki.model.LdapUser','Boatto Laurent',1,'ch.epfl.kis.polywiki.model.Wiki','administrator'),(2,'157489','ch.epfl.kis.polywiki.model.LdapUser','Boatto Laurent',2,'ch.epfl.kis.polywiki.model.Wiki','administrator'),(3,'133134','ch.epfl.kis.polywiki.model.LdapUser','La Grenouille Kermit',2,'ch.epfl.kis.polywiki.model.Wiki','administrator'),(4,'157489','ch.epfl.kis.polywiki.model.LdapUser','Boatto Laurent',3,'ch.epfl.kis.polywiki.model.Wiki','administrator');
/*!40000 ALTER TABLE `objectRole` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `page`
--

LOCK TABLES `page` WRITE;
/*!40000 ALTER TABLE `page` DISABLE KEYS */;
INSERT INTO `page` VALUES (1,'2018-08-14 10:34:08','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,'index','Home','<p>\r\n  This is it, really\r\n</p>',1),(2,'2018-08-14 10:35:37','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,'page2','A new page','<p>\r\n  A new page\r\n</p>',0),(4,'2018-08-14 10:41:37','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',2,'index','Home','',0),(5,'2018-08-14 10:42:18','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',3,'index','Home','',0);
/*!40000 ALTER TABLE `page` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pageArchive`
--

LOCK TABLES `pageArchive` WRITE;
/*!40000 ALTER TABLE `pageArchive` DISABLE KEYS */;
INSERT INTO `pageArchive` VALUES (1,'2018-08-14 10:32:22','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,1,1,'insert',0,'index','Home',''),(2,'2018-08-14 10:34:01','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,1,2,'update',1,'index','Home','<p>\r\n  This is it\r\n</p>'),(3,'2018-08-14 10:34:08','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,1,3,'update',2,'index','Home','<p>\r\n  This is it, really\r\n</p>'),(4,'2018-08-14 10:35:37','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,2,1,'insert',0,'page2','A new page','<p>\r\n  A new page\r\n</p>'),(5,'2018-08-14 10:38:24','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,3,1,'insert',0,'to-delete','To delete','<p>\r\n  To delete\r\n</p>'),(6,'2018-08-14 10:38:34','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',1,3,2,'delete',5,'to-delete','To delete','<p>\r\n  To delete\r\n</p>'),(7,'2018-08-14 10:41:37','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',2,4,1,'insert',0,'index','Home',''),(8,'2018-08-14 10:42:18','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)',3,5,1,'insert',0,'index','Home','');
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
INSERT INTO `wiki` VALUES (1,'2018-08-14 10:32:20','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)','test-selenium-no-kermit','Test selenium no kermit','Test selenium no kermit',0,NULL,NULL,NULL,NULL,NULL,2,5,NULL),(2,'2018-08-14 10:41:37','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)','test-selenium','Test selenium','Test selenium',0,NULL,NULL,NULL,NULL,NULL,2,5,NULL),(3,'2018-08-14 10:42:18','157489','Boatto Laurent','127.0.0.1 (127.0.0.1)','test-selenium-public','Test selenium public','Test selenium public',1,NULL,NULL,NULL,NULL,NULL,2,5,NULL);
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

-- Dump completed on 2018-08-14 10:50:02
