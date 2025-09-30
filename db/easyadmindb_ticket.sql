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
-- Table structure for table `ticket`
--

DROP TABLE IF EXISTS `ticket`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `data_chiusura` date DEFAULT NULL,
  `descrizione` varchar(500) NOT NULL,
  `id_asset` bigint NOT NULL,
  `id_user` bigint NOT NULL,
  `nome` varchar(100) NOT NULL,
  `data_apertura` date NOT NULL,
  `stato` enum('APERTO','IN_LAVORAZIONE','RIFIUTATO','RISOLTO') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket`
--

LOCK TABLES `ticket` WRITE;
/*!40000 ALTER TABLE `ticket` DISABLE KEYS */;
INSERT INTO `ticket` VALUES (1,NULL,'Il touch screen del tablet non risponde ai comandi.',2,2,'Touch screen Galaxy Tab S8+ bloccato','2025-05-06','APERTO'),(2,NULL,'Il mouse esegue doppi click anche con una singola pressione.',4,3,'Doppio click involontario con Mouse MX Master 3','2025-05-06','APERTO'),(3,'2025-05-07','Le persone non mi sentono durante le chiamate.',7,6,'Microfono OnePlus 11 Pro non funziona','2025-05-06','RISOLTO'),(4,NULL,'Alcuni tasti della tastiera meccanica rimangono premuti.',8,7,'Tasti Tastiera K70 RGB bloccati','2025-05-06','IN_LAVORAZIONE'),(5,NULL,'La batteria del cellulare si scarica molto velocemente.',3,2,'Batteria Mi 13 Pro si scarica rapidamente','2025-05-07','IN_LAVORAZIONE'),(6,NULL,'Il computer desktop è diventato molto lento nell\'ultimo periodo.',5,4,'Computer OptiPlex lento','2025-05-07','IN_LAVORAZIONE'),(7,'2025-05-09','Non si sente alcun suono dagli altoparlanti del tablet.',9,8,'Problema audio Tablet Tab P11 Pro','2025-05-09','RISOLTO');
/*!40000 ALTER TABLE `ticket` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-05-16 12:53:01
