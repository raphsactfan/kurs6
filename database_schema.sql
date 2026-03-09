-- --------------------------------------------------------
-- Хост:                         127.0.0.1
-- Версия сервера:               8.3.0 - MySQL Community Server - GPL
-- Операционная система:         Win64
-- HeidiSQL Версия:              12.8.0.6908
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Дамп структуры базы данных pharmacydb
CREATE DATABASE IF NOT EXISTS `pharmacydb` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `pharmacydb`;

-- Дамп структуры для таблица pharmacydb.address
CREATE TABLE IF NOT EXISTS `address` (
  `AddressID` int NOT NULL AUTO_INCREMENT,
  `Country` varchar(100) NOT NULL,
  `City` varchar(100) NOT NULL,
  `Street` varchar(255) NOT NULL,
  PRIMARY KEY (`AddressID`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.address: ~8 rows (приблизительно)
INSERT INTO `address` (`AddressID`, `Country`, `City`, `Street`) VALUES
	(1, 'Беларусь', 'Минск', 'Обойная 25'),
	(3, 'Беларусь', 'Витебск', 'Виноградная 56'),
	(4, 'Беларусь', 'Минск', 'Соснова 23'),
	(5, 'Беларусь', 'Минск', 'Звездная 153'),
	(6, 'Беларусь', 'Брест', 'Машерова 47'),
	(7, 'Беларусь', 'Минск', 'Дзержинского 34'),
	(8, 'Беларусь', 'Минск', 'ул.Веры Хоружей 17'),
	(9, 'Беларусь', 'Брест', 'Болотная 48');

-- Дамп структуры для таблица pharmacydb.client
CREATE TABLE IF NOT EXISTS `client` (
  `ClientID` int NOT NULL AUTO_INCREMENT,
  `Name` varchar(255) NOT NULL,
  `Phone` varchar(20) DEFAULT NULL,
  `AddressID` int DEFAULT NULL,
  PRIMARY KEY (`ClientID`),
  KEY `AddressID` (`AddressID`),
  CONSTRAINT `client_ibfk_1` FOREIGN KEY (`AddressID`) REFERENCES `address` (`AddressID`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.client: ~2 rows (приблизительно)
INSERT INTO `client` (`ClientID`, `Name`, `Phone`, `AddressID`) VALUES
	(1, 'Медицинский центр "Гиппократ"', '+375331232356', 6),
	(2, 'Аптека "Ваше Здоровье"', '+375296587412', 7),
	(3, 'Аптека "Добрыя лекi"', '+375178457694', 8);

-- Дамп структуры для таблица pharmacydb.delivery
CREATE TABLE IF NOT EXISTS `delivery` (
  `DeliveryID` int NOT NULL AUTO_INCREMENT,
  `SupplierID` int DEFAULT NULL,
  `WarehouseID` int DEFAULT NULL,
  `DeliveryDate` date NOT NULL,
  `ResponsibleUserID` int DEFAULT NULL,
  PRIMARY KEY (`DeliveryID`),
  KEY `SupplierID` (`SupplierID`),
  KEY `WarehouseID` (`WarehouseID`),
  KEY `ResponsibleUserID` (`ResponsibleUserID`),
  CONSTRAINT `delivery_ibfk_1` FOREIGN KEY (`SupplierID`) REFERENCES `supplier` (`SupplierID`) ON DELETE CASCADE,
  CONSTRAINT `delivery_ibfk_2` FOREIGN KEY (`WarehouseID`) REFERENCES `warehouse` (`WarehouseID`) ON DELETE CASCADE,
  CONSTRAINT `delivery_ibfk_3` FOREIGN KEY (`ResponsibleUserID`) REFERENCES `user` (`UserID`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.delivery: ~5 rows (приблизительно)
INSERT INTO `delivery` (`DeliveryID`, `SupplierID`, `WarehouseID`, `DeliveryDate`, `ResponsibleUserID`) VALUES
	(4, 1, 1, '2025-12-04', 2),
	(5, 1, 1, '2025-12-04', 2),
	(6, 2, 1, '2025-12-05', 2),
	(7, 1, 1, '2025-12-12', 2),
	(8, 3, 2, '2025-12-18', 1);

-- Дамп структуры для таблица pharmacydb.drug
CREATE TABLE IF NOT EXISTS `drug` (
  `DrugID` int NOT NULL AUTO_INCREMENT,
  `Name` varchar(255) NOT NULL,
  `Manufacturer` varchar(255) NOT NULL,
  `ExpirationDate` int NOT NULL,
  PRIMARY KEY (`DrugID`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.drug: ~4 rows (приблизительно)
INSERT INTO `drug` (`DrugID`, `Name`, `Manufacturer`, `ExpirationDate`) VALUES
	(1, 'Клотримазол', 'Седейт Хэлскэр', 36),
	(2, 'Детралекс', 'СЕРВЬЕ', 24),
	(3, 'Клофранил', 'САН Фармасьютикалз', 48),
	(4, 'Лактулоза', 'Технолог ЧАО', 24);

-- Дамп структуры для таблица pharmacydb.drug_delivery
CREATE TABLE IF NOT EXISTS `drug_delivery` (
  `DrugID` int NOT NULL,
  `DeliveryID` int NOT NULL,
  `Price` decimal(10,2) NOT NULL,
  `Quantity` int NOT NULL,
  PRIMARY KEY (`DrugID`,`DeliveryID`),
  KEY `DeliveryID` (`DeliveryID`),
  CONSTRAINT `drug_delivery_ibfk_1` FOREIGN KEY (`DrugID`) REFERENCES `drug` (`DrugID`) ON DELETE CASCADE,
  CONSTRAINT `drug_delivery_ibfk_2` FOREIGN KEY (`DeliveryID`) REFERENCES `delivery` (`DeliveryID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.drug_delivery: ~7 rows (приблизительно)
INSERT INTO `drug_delivery` (`DrugID`, `DeliveryID`, `Price`, `Quantity`) VALUES
	(1, 4, 63.50, 4),
	(1, 7, 63.50, 5),
	(2, 4, 56.00, 2),
	(2, 8, 45.00, 10),
	(3, 6, 47.50, 20),
	(4, 4, 80.00, 3),
	(4, 5, 80.00, 10),
	(4, 7, 80.00, 7);

-- Дамп структуры для таблица pharmacydb.drug_sale
CREATE TABLE IF NOT EXISTS `drug_sale` (
  `SaleID` int NOT NULL,
  `DrugID` int NOT NULL,
  `Price` decimal(10,2) NOT NULL,
  `Quantity` int NOT NULL,
  PRIMARY KEY (`SaleID`,`DrugID`),
  KEY `DrugID` (`DrugID`),
  CONSTRAINT `drug_sale_ibfk_1` FOREIGN KEY (`SaleID`) REFERENCES `sale` (`SaleID`) ON DELETE CASCADE,
  CONSTRAINT `drug_sale_ibfk_2` FOREIGN KEY (`DrugID`) REFERENCES `drug` (`DrugID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.drug_sale: ~9 rows (приблизительно)
INSERT INTO `drug_sale` (`SaleID`, `DrugID`, `Price`, `Quantity`) VALUES
	(2, 4, 100.00, 3),
	(3, 4, 80.00, 4),
	(4, 1, 63.50, 2),
	(4, 2, 56.00, 1),
	(4, 4, 80.00, 1),
	(5, 3, 70.00, 5),
	(6, 1, 85.00, 2),
	(6, 3, 60.00, 9),
	(6, 4, 95.00, 7),
	(7, 2, 55.00, 10);

-- Дамп структуры для таблица pharmacydb.sale
CREATE TABLE IF NOT EXISTS `sale` (
  `SaleID` int NOT NULL AUTO_INCREMENT,
  `ClientID` int DEFAULT NULL,
  `WarehouseID` int DEFAULT NULL,
  `SaleDate` date NOT NULL,
  `ResponsibleUserID` int DEFAULT NULL,
  PRIMARY KEY (`SaleID`),
  KEY `ClientID` (`ClientID`),
  KEY `WarehouseID` (`WarehouseID`),
  KEY `ResponsibleUserID` (`ResponsibleUserID`),
  CONSTRAINT `sale_ibfk_1` FOREIGN KEY (`ClientID`) REFERENCES `client` (`ClientID`) ON DELETE CASCADE,
  CONSTRAINT `sale_ibfk_2` FOREIGN KEY (`WarehouseID`) REFERENCES `warehouse` (`WarehouseID`) ON DELETE CASCADE,
  CONSTRAINT `sale_ibfk_3` FOREIGN KEY (`ResponsibleUserID`) REFERENCES `user` (`UserID`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.sale: ~6 rows (приблизительно)
INSERT INTO `sale` (`SaleID`, `ClientID`, `WarehouseID`, `SaleDate`, `ResponsibleUserID`) VALUES
	(2, 1, 1, '2025-12-05', 2),
	(3, 1, 1, '2025-12-05', 2),
	(4, 2, 1, '2025-12-05', 2),
	(5, 2, 1, '2025-12-06', 1),
	(6, 3, 1, '2025-12-12', 2),
	(7, 2, 2, '2025-12-18', 1);

-- Дамп структуры для таблица pharmacydb.supplier
CREATE TABLE IF NOT EXISTS `supplier` (
  `SupplierID` int NOT NULL AUTO_INCREMENT,
  `Name` varchar(255) NOT NULL,
  `ContactPerson` varchar(255) DEFAULT NULL,
  `Phone` varchar(20) DEFAULT NULL,
  `AddressID` int DEFAULT NULL,
  PRIMARY KEY (`SupplierID`),
  KEY `AddressID` (`AddressID`),
  CONSTRAINT `supplier_ibfk_1` FOREIGN KEY (`AddressID`) REFERENCES `address` (`AddressID`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.supplier: ~2 rows (приблизительно)
INSERT INTO `supplier` (`SupplierID`, `Name`, `ContactPerson`, `Phone`, `AddressID`) VALUES
	(1, 'ПрепаратыБай', 'Смирнова И.В.', '+375331458711', 1),
	(2, 'ФармаГарант', 'Иванов И.И.', '+375298796542', 3),
	(3, 'Ваше Здоровье', 'Елец А.Е.', '+375441548695', 9);

-- Дамп структуры для таблица pharmacydb.supplier_drug
CREATE TABLE IF NOT EXISTS `supplier_drug` (
  `SupplierID` int NOT NULL,
  `DrugID` int NOT NULL,
  `Price` decimal(10,2) NOT NULL,
  PRIMARY KEY (`SupplierID`,`DrugID`),
  KEY `DrugID` (`DrugID`),
  CONSTRAINT `supplier_drug_ibfk_1` FOREIGN KEY (`SupplierID`) REFERENCES `supplier` (`SupplierID`) ON DELETE CASCADE,
  CONSTRAINT `supplier_drug_ibfk_2` FOREIGN KEY (`DrugID`) REFERENCES `drug` (`DrugID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.supplier_drug: ~6 rows (приблизительно)
INSERT INTO `supplier_drug` (`SupplierID`, `DrugID`, `Price`) VALUES
	(1, 1, 63.50),
	(1, 2, 56.00),
	(1, 4, 80.00),
	(2, 3, 47.50),
	(3, 1, 60.00),
	(3, 2, 45.00),
	(3, 4, 85.00);

-- Дамп структуры для таблица pharmacydb.user
CREATE TABLE IF NOT EXISTS `user` (
  `UserID` int NOT NULL AUTO_INCREMENT,
  `Login` varchar(255) NOT NULL,
  `Password` varchar(255) NOT NULL,
  `Role` varchar(50) NOT NULL,
  PRIMARY KEY (`UserID`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.user: ~5 rows (приблизительно)
INSERT INTO `user` (`UserID`, `Login`, `Password`, `Role`) VALUES
	(1, 'admin', '$2b$12$zFaywRbF0O1I35hAYpbSRebaHrYDroU1aZ5qg81ZEumvAG8WfFRWq', 'admin'),
	(2, 'manager', '$2b$12$zFaywRbF0O1I35hAYpbSRebaHrYDroU1aZ5qg81ZEumvAG8WfFRWq', 'manager'),
	(3, 'analyst', '$2a$10$gLmAot92Qc7r4TQSqz0syeT/V73nURwU4/5UfVq2ZgRE8g1mVGxZe', 'analyst'),
	(4, 'admin2', '$2a$10$FWIBVwl7G.gV/azMViEyl.qPWMfLzT1URWh9JV.OwFUjtzdzsGYUq', 'admin'),
	(5, 'usertest', '$2a$10$uccDM0l5TsEFatkW6QdFNeZZRcLiBMIi2T3T0cfJwqaSSz5Woelrm', 'manager'),
	(6, 'NewManager', '$2a$10$iA0mOySg1A6Ecyrw.FK6COtKBf8R0H.BQrMz4pyzUeYDU/QttLSli', 'manager');

-- Дамп структуры для таблица pharmacydb.warehouse
CREATE TABLE IF NOT EXISTS `warehouse` (
  `WarehouseID` int NOT NULL AUTO_INCREMENT,
  `Name` varchar(255) NOT NULL,
  `AddressID` int DEFAULT NULL,
  PRIMARY KEY (`WarehouseID`),
  KEY `AddressID` (`AddressID`),
  CONSTRAINT `warehouse_ibfk_1` FOREIGN KEY (`AddressID`) REFERENCES `address` (`AddressID`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.warehouse: ~2 rows (приблизительно)
INSERT INTO `warehouse` (`WarehouseID`, `Name`, `AddressID`) VALUES
	(1, 'Главный склад', 4),
	(2, 'Склад 2', 5);

-- Дамп структуры для таблица pharmacydb.warehouse_drug
CREATE TABLE IF NOT EXISTS `warehouse_drug` (
  `WarehouseID` int NOT NULL,
  `DrugID` int NOT NULL,
  `Quantity` int NOT NULL,
  PRIMARY KEY (`WarehouseID`,`DrugID`),
  KEY `DrugID` (`DrugID`),
  CONSTRAINT `warehouse_drug_ibfk_1` FOREIGN KEY (`WarehouseID`) REFERENCES `warehouse` (`WarehouseID`) ON DELETE CASCADE,
  CONSTRAINT `warehouse_drug_ibfk_2` FOREIGN KEY (`DrugID`) REFERENCES `drug` (`DrugID`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Дамп данных таблицы pharmacydb.warehouse_drug: ~3 rows (приблизительно)
INSERT INTO `warehouse_drug` (`WarehouseID`, `DrugID`, `Quantity`) VALUES
	(1, 1, 5),
	(1, 2, 1),
	(1, 3, 6),
	(1, 4, 5),
	(2, 2, 0);

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
