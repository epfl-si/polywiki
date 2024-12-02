-- phpMyAdmin SQL Dump
-- version 4.8.5
-- https://www.phpmyadmin.net/
--
-- Host: db
-- Generation Time: Sep 24, 2019 at 01:17 PM
-- Server version: 10.3.14-MariaDB-1:10.3.14+maria~bionic
-- PHP Version: 7.2.14

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET AUTOCOMMIT = 0;
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

use polywiki;

--
-- Database: `polywiki`
--

-- --------------------------------------------------------

--
-- Table structure for table `comment`
--

DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` int(11) NOT NULL,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `pageId` int(11) DEFAULT NULL,
  `content` mediumtext DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

--
-- Dumping data for table `comment`
--

INSERT INTO `comment` (`id`, `created`, `userId`, `userLabel`, `footprint`, `wikiId`, `pageId`, `content`) VALUES
(1, '2018-08-14 10:37:34', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 1, 'This is a comment');

-- --------------------------------------------------------

--
-- Table structure for table `deletedPage`
--

DROP TABLE IF EXISTS `deletedPage`;
CREATE TABLE `deletedPage` (
  `id` int(11) NOT NULL,
  `pageId` int(11) DEFAULT NULL,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `content` mediumtext DEFAULT NULL,
  `numComment` int(11) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

--
-- Dumping data for table `deletedPage`
--

INSERT INTO `deletedPage` (`id`, `pageId`, `created`, `userId`, `userLabel`, `footprint`, `wikiId`, `name`, `title`, `content`, `numComment`) VALUES
(1, 3, '2018-08-14 10:38:34', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 'to-delete', 'To delete', '<p>\r\n  To delete\r\n</p>', 0);

-- --------------------------------------------------------

--
-- Table structure for table `maskedWiki`
--

DROP TABLE IF EXISTS `maskedWiki`;
CREATE TABLE `maskedWiki` (
  `id` int(11) NOT NULL,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `wikiLabel` varchar(255) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

-- --------------------------------------------------------

--
-- Table structure for table `objectRole`
--

DROP TABLE IF EXISTS `objectRole`;
CREATE TABLE `objectRole` (
  `id` int(11) NOT NULL,
  `principalName` varchar(255) DEFAULT NULL,
  `principalClassName` varchar(255) DEFAULT NULL,
  `principalLabel` varchar(255) DEFAULT NULL,
  `businessObjectId` int(11) DEFAULT NULL,
  `businessObjectClassName` varchar(255) DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

--
-- Dumping data for table `objectRole`
--

INSERT INTO `objectRole` (`id`, `principalName`, `principalClassName`, `principalLabel`, `businessObjectId`, `businessObjectClassName`, `role`) VALUES
(1, '157489', 'ch.epfl.kis.polywiki.model.LdapUser', 'Boatto Laurent', 1, 'ch.epfl.kis.polywiki.model.Wiki', 'administrator'),
(2, '157489', 'ch.epfl.kis.polywiki.model.LdapUser', 'Boatto Laurent', 2, 'ch.epfl.kis.polywiki.model.Wiki', 'administrator'),
(3, '133134', 'ch.epfl.kis.polywiki.model.LdapUser', 'La Grenouille Kermit', 2, 'ch.epfl.kis.polywiki.model.Wiki', 'administrator'),
(4, '157489', 'ch.epfl.kis.polywiki.model.LdapUser', 'Boatto Laurent', 3, 'ch.epfl.kis.polywiki.model.Wiki', 'administrator'),
(5, '121769', 'ch.epfl.kis.polywiki.model.LdapUser', 'Cangiani Giovanni', 4, 'ch.epfl.kis.polywiki.model.Wiki', 'administrator');

-- --------------------------------------------------------

--
-- Table structure for table `page`
--

DROP TABLE IF EXISTS `page`;
CREATE TABLE `page` (
  `id` int(11) NOT NULL,
  `created` datetime DEFAULT NULL,
  `userId` varchar(255) DEFAULT NULL,
  `userLabel` varchar(255) DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `content` mediumtext DEFAULT NULL,
  `numComment` int(11) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

--
-- Dumping data for table `page`
--

INSERT INTO `page` (`id`, `created`, `userId`, `userLabel`, `footprint`, `wikiId`, `name`, `title`, `content`, `numComment`) VALUES
(1, '2018-08-14 10:34:08', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 'index', 'Home', '<p>\r\n  This is it, really\r\n</p>', 1),
(2, '2018-08-14 10:35:37', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 'page2', 'A new page', '<p>\r\n  A new page\r\n</p>', 0),
(4, '2018-08-14 10:41:37', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 2, 'index', 'Home', '', 0),
(5, '2018-08-14 10:42:18', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 3, 'index', 'Home', '', 0),
(6, '2019-09-24 13:15:10', '121769', 'Cangiani Giovanni', '127.0.0.1 (127.0.0.1)', 4, 'index', 'Home', '<p>\r\n  Lorem ipsum dolor sit amet, consectetur adipisicing elit, sed do eiusmod<br />\r\n  tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam,<br />\r\n  quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo<br />\r\n  consequat. Duis aute irure dolor in reprehenderit in <strong>voluptate</strong> velit esse<br />\r\n  cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non<br />\r\n  proident, sunt in culpa qui officia deserunt mollit anim id est <s>laborum</s>.\r\n</p>\r\n\r\n<p>\r\n  <img alt=\"\" src=\"/first/documents/DSC00087.JPG\" style=\"height:270px; width:480px\" />\r\n</p>', 0);

-- --------------------------------------------------------

--
-- Table structure for table `pageArchive`
--

DROP TABLE IF EXISTS `pageArchive`;
CREATE TABLE `pageArchive` (
  `id` int(11) NOT NULL,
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
  `content` mediumtext DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

--
-- Dumping data for table `pageArchive`
--

INSERT INTO `pageArchive` (`id`, `created`, `userId`, `userLabel`, `footprint`, `wikiId`, `pageId`, `version`, `action`, `previousId`, `name`, `title`, `content`) VALUES
(1, '2018-08-14 10:32:22', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 1, 1, 'insert', 0, 'index', 'Home', ''),
(2, '2018-08-14 10:34:01', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 1, 2, 'update', 1, 'index', 'Home', '<p>\r\n  This is it\r\n</p>'),
(3, '2018-08-14 10:34:08', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 1, 3, 'update', 2, 'index', 'Home', '<p>\r\n  This is it, really\r\n</p>'),
(4, '2018-08-14 10:35:37', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 2, 1, 'insert', 0, 'page2', 'A new page', '<p>\r\n  A new page\r\n</p>'),
(5, '2018-08-14 10:38:24', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 3, 1, 'insert', 0, 'to-delete', 'To delete', '<p>\r\n  To delete\r\n</p>'),
(6, '2018-08-14 10:38:34', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 1, 3, 2, 'delete', 5, 'to-delete', 'To delete', '<p>\r\n  To delete\r\n</p>'),
(7, '2018-08-14 10:41:37', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 2, 4, 1, 'insert', 0, 'index', 'Home', ''),
(8, '2018-08-14 10:42:18', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 3, 5, 1, 'insert', 0, 'index', 'Home', ''),
(9, '2019-09-24 13:09:41', '121769', 'Cangiani Giovanni', '172.21.0.3 (192.168.129.1, 192.168.129.2)', 4, 6, 1, 'insert', 0, 'index', 'Home', ''),
(10, '2019-09-24 13:14:11', '121769', 'Cangiani Giovanni', '172.21.0.3 (192.168.129.1, 192.168.129.2)', 4, 6, 2, 'update', 9, 'index', 'Home', '<p>\r\n  Lorem ipsum dolor sit amet, consectetur adipisicing elit, sed do eiusmod<br />\r\n  tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam,<br />\r\n  quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo<br />\r\n  consequat. Duis aute irure dolor in reprehenderit in <strong>voluptate</strong> velit esse<br />\r\n  cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non<br />\r\n  proident, sunt in culpa qui officia deserunt mollit anim id est <s>laborum</s>.\r\n</p>\r\n\r\n<p>\r\n  <img alt=\"\" src=\"https://wiki.dev.jkldsa.com/first/documents/DSC00087.JPG\" style=\"height:270px; width:480px\" />\r\n</p>'),
(11, '2019-09-24 13:15:10', '121769', 'Cangiani Giovanni', '172.21.0.3 (192.168.129.1, 192.168.129.2)', 4, 6, 3, 'update', 10, 'index', 'Home', '<p>\r\n  Lorem ipsum dolor sit amet, consectetur adipisicing elit, sed do eiusmod<br />\r\n  tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam,<br />\r\n  quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo<br />\r\n  consequat. Duis aute irure dolor in reprehenderit in <strong>voluptate</strong> velit esse<br />\r\n  cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non<br />\r\n  proident, sunt in culpa qui officia deserunt mollit anim id est <s>laborum</s>.\r\n</p>\r\n\r\n<p>\r\n  <img alt=\"\" src=\"/first/documents/DSC00087.JPG\" style=\"height:270px; width:480px\" />\r\n</p>');

-- --------------------------------------------------------

--
-- Table structure for table `roleEntry`
--

DROP TABLE IF EXISTS `roleEntry`;
CREATE TABLE `roleEntry` (
  `id` int(11) NOT NULL,
  `userId` int(11) DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

-- --------------------------------------------------------

--
-- Table structure for table `subscription`
--

DROP TABLE IF EXISTS `subscription`;
CREATE TABLE `subscription` (
  `id` int(11) NOT NULL,
  `created` datetime DEFAULT NULL,
  `footprint` varchar(255) DEFAULT NULL,
  `wikiId` int(11) DEFAULT NULL,
  `pageId` int(11) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `code` varchar(8) DEFAULT NULL,
  `confirmed` tinyint(1) DEFAULT NULL,
  `comments` tinyint(1) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

-- --------------------------------------------------------

--
-- Table structure for table `wiki`
--

DROP TABLE IF EXISTS `wiki`;
CREATE TABLE `wiki` (
  `id` int(11) NOT NULL,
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
  `contactEmail` varchar(255) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

--
-- Dumping data for table `wiki`
--

INSERT INTO `wiki` (`id`, `created`, `userId`, `userLabel`, `footprint`, `name`, `label`, `description`, `isPublic`, `cssUrl`, `baseUrl`, `head`, `footer`, `languages`, `templateId`, `themeId`, `contactEmail`) VALUES
(1, '2018-08-14 10:32:20', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 'test-selenium-no-kermit', 'Test selenium no kermit', 'Test selenium no kermit', 0, NULL, NULL, NULL, NULL, NULL, 2, 5, NULL),
(2, '2018-08-14 10:41:37', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 'test-selenium', 'Test selenium', 'Test selenium', 0, NULL, NULL, NULL, NULL, NULL, 2, 5, NULL),
(3, '2018-08-14 10:42:18', '157489', 'Boatto Laurent', '127.0.0.1 (127.0.0.1)', 'test-selenium-public', 'Test selenium public', 'Test selenium public', 1, NULL, NULL, NULL, NULL, NULL, 2, 5, NULL),
(4, '2019-09-24 13:09:41', '121769', 'Cangiani Giovanni', '172.21.0.3 (192.168.129.1, 192.168.129.2)', 'first', 'The very first', 'Lorem ipsum dolor sit amet, consectetur adipisicing elit, sed do eiusmod\r\ntempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam,\r\nquis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo\r\nconsequat. Duis aute irure dolor in reprehenderit in voluptate velit esse\r\ncillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non\r\nproident, sunt in culpa qui officia deserunt mollit anim id est laborum.', 1, NULL, NULL, NULL, NULL, NULL, 2, 5, NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `comment`
--
ALTER TABLE `comment`
  ADD PRIMARY KEY (`id`),
  ADD KEY `pageIdIndex` (`pageId`),
  ADD KEY `wikiIdIndex` (`wikiId`);

--
-- Indexes for table `deletedPage`
--
ALTER TABLE `deletedPage`
  ADD PRIMARY KEY (`id`),
  ADD KEY `wikiIdIndex` (`wikiId`),
  ADD KEY `pageIdIndex` (`pageId`);

--
-- Indexes for table `maskedWiki`
--
ALTER TABLE `maskedWiki`
  ADD PRIMARY KEY (`id`),
  ADD KEY `userIdIndex` (`userId`);

--
-- Indexes for table `objectRole`
--
ALTER TABLE `objectRole`
  ADD PRIMARY KEY (`id`),
  ADD KEY `principalClassNameIndex` (`principalClassName`),
  ADD KEY `principalNameIndex` (`principalName`),
  ADD KEY `businessObjectClassNameIndex` (`businessObjectClassName`),
  ADD KEY `businessObjectIdIndex` (`businessObjectId`);

--
-- Indexes for table `page`
--
ALTER TABLE `page`
  ADD PRIMARY KEY (`id`),
  ADD KEY `nameIndex` (`name`),
  ADD KEY `wikiIdIndex` (`wikiId`);

--
-- Indexes for table `pageArchive`
--
ALTER TABLE `pageArchive`
  ADD PRIMARY KEY (`id`),
  ADD KEY `pageIdIndex` (`pageId`),
  ADD KEY `wikiIdIndex` (`wikiId`);

--
-- Indexes for table `roleEntry`
--
ALTER TABLE `roleEntry`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `subscription`
--
ALTER TABLE `subscription`
  ADD PRIMARY KEY (`id`),
  ADD KEY `pageIdIndex` (`pageId`),
  ADD KEY `wikiIdIndex` (`wikiId`);

--
-- Indexes for table `wiki`
--
ALTER TABLE `wiki`
  ADD PRIMARY KEY (`id`),
  ADD KEY `nameIndex` (`name`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `comment`
--
ALTER TABLE `comment`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `deletedPage`
--
ALTER TABLE `deletedPage`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `maskedWiki`
--
ALTER TABLE `maskedWiki`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `objectRole`
--
ALTER TABLE `objectRole`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `page`
--
ALTER TABLE `page`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `pageArchive`
--
ALTER TABLE `pageArchive`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `roleEntry`
--
ALTER TABLE `roleEntry`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `subscription`
--
ALTER TABLE `subscription`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `wiki`
--
ALTER TABLE `wiki`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
