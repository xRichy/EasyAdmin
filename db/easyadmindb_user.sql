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
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) DEFAULT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `role` tinyint DEFAULT NULL,
  `surname` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKob8kqyqqgmefl0aco34akdtpe` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'richard.minerba@lutech.it','https://th.bing.com/th/id/R.bf860f9c7469454f514dd87fea56e7a9?rik=RiK0aQw36B52fQ&pid=ImgRaw&r=0','Richard','$2a$10$NsEd.YU72rvkKRGWCWDw2.LcqIlW5Agsd.62sPqvCedEEnN7URtfO','3382491219',0,'Minerba'),(2,'marco.gialli@lutech.it','https://i.pinimg.com/736x/4f/a7/e5/4fa7e50f52bb387fd4d41382eaaf4dd3.jpg','Marco','$2a$10$H2B6nhFZEmnKy3Jh2GmFXObrWVdI67fLJwL7FUIFHi6osarjUREEu','3331234567',1,'Gialli'),(3,'sofia.russo@lutech.it','https://i.pinimg.com/736x/88/db/6f/88db6fd38202de80d7c7c3964783cb04.jpg','Sofia','$2a$10$2DRbRQyE4qWTqgGaxewqYuxLxa1iFrt8jFO.yPxA/0uovBrtw7abm','3331234567',1,'Russo'),(4,'antonio.ferrari@lutech.it','https://i.pinimg.com/236x/2e/fe/11/2efe116eac77b4939bcb5d0e6948ceb1.jpg','Antonio','$2a$10$Q/risei7Fye2g9UOXUjIbek7sx6Bb7f7xjmCJ571mbtVtHacUQ3xq','3339876543',2,'Ferrari'),(5,'elena.bianchi@lutech.it','https://i.pinimg.com/originals/e1/45/a5/e145a59550597c46201c1ea6e25fcd6e.jpg','Elena','$2a$10$WXsz6ssaTIANX3PX1nVT1e2rfdJly2EMMLe3AlQ9plnp5Ot4vGYh2','3331122334',2,'Bianchi'),(6,'davide.martini@lutech.it','https://mir-s3-cdn-cf.behance.net/project_modules/max_1200/9198ce95636919.5f60f2dda90ca.jpg','Davide','$2a$10$lKgyxgIerszUNl.2iknlR.MzGtcloSnD2vmkYJ3qEtFExmPu4Jlmm','3338899001',2,'Martini'),(7,'federico.lombardi@lutech.it','https://i.pinimg.com/1200x/7b/4a/d5/7b4ad5de8deae9c84f2e157a73bd031d.jpg','Federico','$2a$10$rCJHQ2tmKJW8Dc7/Gzw4DOBX7J/S8etoaKp0WBgKNupz7OBHKpVti','3334455667',2,'Lombardi'),(8,'lorenzo.gentile@lutech.it','https://i.pinimg.com/736x/39/a4/71/39a47159059f38a954d77e5dcae6f0db.jpg','Lorenzo','$2a$10$bPod0957Vq7201VcNiGiVe32b2jw1HFLHlRmuaFdm9PzPBrclXbAu','3333344556',2,'Gentile'),(9,'stefano.mancini@lutech.it','https://i.pinimg.com/236x/2e/fe/11/2efe116eac77b4939bcb5d0e6948ceb1.jpg','Stefano','$2a$10$kwUf/umVAp66PFjPkwuCne5Edli/sNZi4B/ay23GI/miVfa7YjAQe','3484455667',2,'Mancini'),(10,'alessio.santi@lutech.it','https://i.pinimg.com/736x/4f/a7/e5/4fa7e50f52bb387fd4d41382eaaf4dd3.jpg','Alessio','$2a$10$PCmpx7MpcTHPbhsZTVu1fuNyHa7Jw9/ybWXU.SypEZ1CceMuf8B62','3503344556',2,'Santi'),(11,'simone.greco@lutech.it','https://mir-s3-cdn-cf.behance.net/project_modules/max_1200/9198ce95636919.5f60f2dda90ca.jpg','Simone','$2a$10$6cO3JcZQWh5INmD.lGoy/uVHHXhZJ3yNvP2RpZxGK0/w0k8LZNSt6','3129865095',2,'Greco');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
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
