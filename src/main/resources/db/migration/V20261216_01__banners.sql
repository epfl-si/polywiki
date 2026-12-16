-- Banners: time-windowed messages shown at the top of the front-office
-- pages. Of the banners matching the current time, the one with the
-- highest id wins (BannerService.current()); there is no back-office
-- form yet — rows are inserted through SQL.

CREATE TABLE `banner` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `start` datetime DEFAULT NULL,
  `end` datetime DEFAULT NULL,
  `message` text DEFAULT NULL,
  `style` varchar(16) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
