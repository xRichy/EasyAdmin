-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: easyadmindb
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `asset`
--

DROP TABLE IF EXISTS `asset`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `asset` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `marca` varchar(50) NOT NULL,
  `data_guasto` date DEFAULT NULL,
  `id_user` bigint DEFAULT NULL,
  `nome` varchar(100) NOT NULL,
  `data_acquisto` date NOT NULL,
  `stato` enum('ATTIVO','DISMESSO','GUASTO','IN_MANUTENZIONE') NOT NULL,
  `tipologia` varchar(50) NOT NULL,
  `data_assegnazione_utente` date DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `asset`
--

LOCK TABLES `asset` WRITE;
/*!40000 ALTER TABLE `asset` DISABLE KEYS */;
INSERT INTO `asset` VALUES (1,'Apple',NULL,1,'Mac M1','2025-05-06','ATTIVO','Computer','2025-05-07'),(2,'Samsung',NULL,2,'Galaxy Tab S8+','2025-05-01','ATTIVO','Tablet','2025-05-06'),(3,'Xiaomi',NULL,2,'Mi 13 Pro','2025-05-05','ATTIVO','Cellulare','2025-05-06'),(4,'Logitech','2025-04-29',3,'Mouse MX Master 3','2025-04-01','GUASTO','Mouse','2025-04-08'),(5,'Dell',NULL,4,'OptiPlex 7090','2025-02-04','ATTIVO','Computer','2025-03-11'),(6,'Apple',NULL,5,'iPad Air (5th Gen)','2024-11-05','ATTIVO','Tablet','2025-01-07'),(7,'OnePlus',NULL,6,'OnePlus 11 Pro','2025-03-04','ATTIVO','Cellulare','2025-03-20'),(8,'Corsair',NULL,7,'Tastiera K70 RGB','2025-04-22','ATTIVO','Tastiera','2025-05-01'),(9,'Lenovo',NULL,8,'Tab P11 Pro Gen 2','2025-03-05','ATTIVO','Tablet','2025-04-24'),(10,'Google',NULL,NULL,'Pixel 8 Pro','2025-04-08','DISMESSO','Cellulare',NULL),(11,'Apple',NULL,11,'Magic Mouse','2025-05-06','ATTIVO','Mouse','2025-05-11'),(12,'Oppo','2024-11-05',NULL,'Find X6 Pro','2024-05-14','IN_MANUTENZIONE','Cellulare',NULL);
/*!40000 ALTER TABLE `asset` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-05-16 12:53:02
