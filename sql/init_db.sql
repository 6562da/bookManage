SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS book_manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE book_manage;

-- ----------------------------
-- Table structure for userinfo
-- ----------------------------
DROP TABLE IF EXISTS `userinfo`;
CREATE TABLE `userinfo` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(30) NOT NULL COMMENT '用户名',
  `pwd` varchar(40) NOT NULL COMMENT '密码',
  `role` varchar(20) NOT NULL COMMENT '角色',
  `nickname` varchar(30) NOT NULL COMMENT '昵称',
  `introduce` varchar(50) DEFAULT NULL COMMENT '自我介绍',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- Table structure for books
-- ----------------------------
DROP TABLE IF EXISTS `books`;
CREATE TABLE `books` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `bookname` varchar(100) NOT NULL COMMENT '书名',
  `author` varchar(100) NOT NULL COMMENT '作者',
  `price` decimal(8,2) NOT NULL COMMENT '价格',
  `isbn` varchar(20) NOT NULL COMMENT 'ISBN',
  `company` varchar(100) NOT NULL COMMENT '出版社',
  `num` int(11) NOT NULL COMMENT '数量',
  `comment` varchar(200) NOT NULL COMMENT '图书介绍',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- ----------------------------
-- Procedure to generate test data for userinfo
-- ----------------------------
DROP PROCEDURE IF EXISTS generate_user_data;
DELIMITER $$
CREATE PROCEDURE generate_user_data()
BEGIN
    DECLARE i INT DEFAULT 0;
    DECLARE v_username VARCHAR(30);
    DECLARE v_role VARCHAR(20);
    
    WHILE i < 100 DO
        SET i = i + 1;
        SET v_username = CONCAT('user', i);
        -- Alternate roles
        IF i % 10 = 0 THEN
            SET v_role = '管理员';
        ELSE
            SET v_role = '用户';
        END IF;
        
        INSERT INTO `userinfo` (`username`, `pwd`, `role`, `nickname`, `introduce`) 
        VALUES (
            v_username, 
            'e10adc3949ba59abbe56e057f20f883e', -- MD5 for '123456'
            v_role, 
            CONCAT('Nick', i), 
            CONCAT('Intro for user ', i)
        );
    END WHILE;
    -- Add a specific admin account
    INSERT INTO `userinfo` (`username`, `pwd`, `role`, `nickname`, `introduce`) 
    VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 'SuperAdmin', 'System Administrator');
END$$
DELIMITER ;

-- ----------------------------
-- Procedure to generate test data for books
-- ----------------------------
DROP PROCEDURE IF EXISTS generate_book_data;
DELIMITER $$
CREATE PROCEDURE generate_book_data()
BEGIN
    DECLARE i INT DEFAULT 0;
    
    WHILE i < 500 DO
        SET i = i + 1;
        INSERT INTO `books` (`bookname`, `author`, `price`, `isbn`, `company`, `num`, `comment`) 
        VALUES (
            CONCAT('Book Name ', i), 
            CONCAT('Author ', FLOOR(1 + RAND() * 100)), 
            ROUND(10 + RAND() * 100, 2), 
            CONCAT('978-7-', FLOOR(1000 + RAND() * 9000), '-', FLOOR(100 + RAND() * 900), '-', FLOOR(0 + RAND() * 9)), 
            CONCAT('Publisher ', FLOOR(1 + RAND() * 50)), 
            FLOOR(1 + RAND() * 50), 
            CONCAT('Description for book ', i)
        );
    END WHILE;
END$$
DELIMITER ;

-- ----------------------------
-- Execute procedures
-- ----------------------------
CALL generate_user_data();
CALL generate_book_data();

-- ----------------------------
-- Clean up procedures
-- ----------------------------
DROP PROCEDURE IF EXISTS generate_user_data;
DROP PROCEDURE IF EXISTS generate_book_data;

SELECT 'Database initialization completed successfully.' as status;
