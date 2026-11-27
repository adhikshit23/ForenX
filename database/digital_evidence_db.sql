-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: digital_evidence_db
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `audit_logs`
--

DROP TABLE IF EXISTS `audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_logs` (
  `log_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `activity_description` text,
  `activity_type` varchar(100) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `case_id` int DEFAULT NULL,
  `evidence_id` int DEFAULT NULL,
  `outcome` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`log_id`),
  KEY `user_id` (`user_id`),
  KEY `case_id` (`case_id`),
  KEY `evidence_id` (`evidence_id`),
  CONSTRAINT `audit_logs_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `audit_logs_ibfk_2` FOREIGN KEY (`case_id`) REFERENCES `investigation_cases` (`case_id`),
  CONSTRAINT `audit_logs_ibfk_3` FOREIGN KEY (`evidence_id`) REFERENCES `evidence` (`evidence_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_logs`
--

LOCK TABLES `audit_logs` WRITE;
/*!40000 ALTER TABLE `audit_logs` DISABLE KEYS */;
INSERT INTO `audit_logs` VALUES (1,1,'Testing audit log database integration','TEST','2026-11-26 18:29:32',1001,1,'SUCCESS'),(2,3,'User logged into the system','LOGIN','2026-11-27 03:02:46',NULL,NULL,'SUCCESS'),(3,3,'User logged out of the system','LOGOUT','2026-11-27 03:02:59',NULL,NULL,'SUCCESS'),(4,3,'User logged into the system','LOGIN','2026-11-27 03:08:46',NULL,NULL,'SUCCESS'),(5,3,'Created a new investigation case','CASE_CREATE','2026-11-27 03:10:01',65,NULL,'SUCCESS'),(6,3,'User logged out of the system','LOGOUT','2026-11-27 03:19:14',NULL,NULL,'SUCCESS'),(7,4,'User logged into the system','LOGIN','2026-11-27 03:20:44',NULL,NULL,'SUCCESS'),(8,4,'Recorded evidence custody transfer','CUSTODY_TRANSFER','2026-11-27 03:22:36',NULL,1,'SUCCESS'),(9,4,'Verified digital evidence integrity','EVIDENCE_VERIFY','2026-11-27 03:23:34',NULL,1,'SUCCESS'),(10,4,'User logged out of the system','LOGOUT','2026-11-27 03:24:52',NULL,NULL,'SUCCESS'),(11,4,'User logged into the system','LOGIN','2026-11-27 03:25:36',NULL,NULL,'SUCCESS'),(12,4,'User logged out of the system','LOGOUT','2026-11-27 03:26:01',NULL,NULL,'SUCCESS');
/*!40000 ALTER TABLE `audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `custody_records`
--

DROP TABLE IF EXISTS `custody_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `custody_records` (
  `record_id` int NOT NULL AUTO_INCREMENT,
  `evidence_id` int NOT NULL,
  `action` varchar(100) DEFAULT NULL,
  `from_user` varchar(100) DEFAULT NULL,
  `to_user` varchar(100) DEFAULT NULL,
  `remarks` text,
  `action_time` datetime DEFAULT NULL,
  PRIMARY KEY (`record_id`),
  KEY `evidence_id` (`evidence_id`),
  CONSTRAINT `custody_records_ibfk_1` FOREIGN KEY (`evidence_id`) REFERENCES `evidence` (`evidence_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `custody_records`
--

LOCK TABLES `custody_records` WRITE;
/*!40000 ALTER TABLE `custody_records` DISABLE KEYS */;
INSERT INTO `custody_records` VALUES (1,1,'Evidence Transfer','Test Investigator','Forensic Expert','Testing custody database integration','2026-11-26 17:36:38'),(2,1,'transfer','project_admin','forensic_expert','Evidence transferred for forensic examination','2026-11-27 03:22:36');
/*!40000 ALTER TABLE `custody_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `evidence`
--

DROP TABLE IF EXISTS `evidence`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `evidence` (
  `evidence_id` int NOT NULL AUTO_INCREMENT,
  `case_id` int NOT NULL,
  `evidence_name` varchar(200) DEFAULT NULL,
  `description` text,
  `evidence_type` varchar(100) DEFAULT NULL,
  `original_file_name` varchar(255) DEFAULT NULL,
  `stored_file_name` varchar(255) DEFAULT NULL,
  `file_path` text,
  `file_size` bigint DEFAULT NULL,
  `sha256_hash` char(64) DEFAULT NULL,
  `submitted_by` varchar(100) DEFAULT NULL,
  `submitted_at` datetime DEFAULT NULL,
  `status` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`evidence_id`),
  KEY `case_id` (`case_id`),
  CONSTRAINT `evidence_ibfk_1` FOREIGN KEY (`case_id`) REFERENCES `investigation_cases` (`case_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `evidence`
--

LOCK TABLES `evidence` WRITE;
/*!40000 ALTER TABLE `evidence` DISABLE KEYS */;
INSERT INTO `evidence` VALUES (1,1001,'Test Digital Evidence','Testing evidence database integration','Document','new.txt','bccac5e4-1de6-42d3-8e5c-446a45c13d1e_new.txt','C:\\Users\\ADITYA BANSAL\\OneDrive\\Desktop\\java project - Copy\\storage\\bccac5e4-1de6-42d3-8e5c-446a45c13d1e_new.txt',0,'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855','Test Investigator','2026-11-26 16:26:43','ACTIVE');
/*!40000 ALTER TABLE `evidence` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `investigation_cases`
--

DROP TABLE IF EXISTS `investigation_cases`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `investigation_cases` (
  `case_id` int NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text,
  `case_type` varchar(100) DEFAULT NULL,
  `status` varchar(50) NOT NULL,
  `investigator_id` varchar(50) DEFAULT NULL,
  `investigator_name` varchar(100) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `investigation_cases`
--

LOCK TABLES `investigation_cases` WRITE;
/*!40000 ALTER TABLE `investigation_cases` DISABLE KEYS */;
INSERT INTO `investigation_cases` VALUES (65,'murder','its a sucide case','forensix','Open','aadi','aadi','2026-11-27 03:10:00'),(1001,'Updated Digital Fraud Investigation','Testing case update in database','Cyber Crime','Under Investigation','INV001','Test Investigator','2026-11-26 15:21:39');
/*!40000 ALTER TABLE `investigation_cases` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(50) NOT NULL,
  `status` varchar(30) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'audit_test_user','TEST_ONLY','ADMIN','ACTIVE','2026-11-26 18:25:20'),(2,'auth_test_user','6d987a391d90fc2451751b2bb85890fc6e452bc057f39a85d8d1fd552f965fb2','INVESTIGATOR','APPROVED','2026-11-26 19:04:47'),(3,'aadi','5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8','INVESTIGATOR','APPROVED','2026-11-27 02:25:15'),(4,'project_admin','6f2cb9dd8f4b65e24e1c3f3fa5bc57982349237f11abceacd45bbcb74d621c25','ADMIN','APPROVED','2026-11-27 02:56:19');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-27  3:39:33
