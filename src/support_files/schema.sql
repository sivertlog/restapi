-- SQLite version of RBAC schema
-- Converted from MySQL 8 dump

-- Table structure for table `component`
DROP TABLE IF EXISTS `component`;
CREATE TABLE `component` (
  `comp_id` INTEGER NOT NULL,
  `comp_name` TEXT,
  `comp_type` INTEGER,
  PRIMARY KEY (`comp_id`)
);

-- Table structure for table `permission`
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission` (
  `perm_id` INTEGER NOT NULL,
  `perm_name` TEXT,
  PRIMARY KEY (`perm_id`)
);

-- Table structure for table `operation`
DROP TABLE IF EXISTS `operation`;
CREATE TABLE `operation` (
  `op_id` INTEGER NOT NULL,
  `op_route` TEXT,
  `op_type` INTEGER,
  PRIMARY KEY (`op_id`)
);

-- Table structure for table `role`
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
  `role_id` INTEGER NOT NULL,
  `role_name` TEXT,
  PRIMARY KEY (`role_id`)
);

-- Table structure for table `user`
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `user_id` INTEGER NOT NULL,
  `user_username` TEXT NOT NULL UNIQUE,
  `user_email` TEXT NOT NULL UNIQUE,
  `user_password_hash` TEXT,
  `user_salt` TEXT,
  PRIMARY KEY (`user_id`)
);

-- Table structure for table `comppermlink`
DROP TABLE IF EXISTS `comppermlink`;
CREATE TABLE `comppermlink` (
  `comp_id` INTEGER NOT NULL,
  `perm_id` INTEGER NOT NULL,
  PRIMARY KEY (`comp_id`, `perm_id`),
  FOREIGN KEY (`comp_id`) REFERENCES `component` (`comp_id`),
  FOREIGN KEY (`perm_id`) REFERENCES `permission` (`perm_id`)
);

-- Table structure for table `oppermlink`
DROP TABLE IF EXISTS `oppermlink`;
CREATE TABLE `oppermlink` (
  `op_id` INTEGER NOT NULL,
  `perm_id` INTEGER NOT NULL,
  PRIMARY KEY (`op_id`, `perm_id`),
  FOREIGN KEY (`op_id`) REFERENCES `operation` (`op_id`),
  FOREIGN KEY (`perm_id`) REFERENCES `permission` (`perm_id`)
);

-- Table structure for table `rolepermlink`
DROP TABLE IF EXISTS `rolepermlink`;
CREATE TABLE `rolepermlink` (
  `role_id` INTEGER NOT NULL,
  `perm_id` INTEGER NOT NULL,
  PRIMARY KEY (`role_id`, `perm_id`),
  FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`),
  FOREIGN KEY (`perm_id`) REFERENCES `permission` (`perm_id`)
);

-- Table structure for table `userrolelink`
DROP TABLE IF EXISTS `userrolelink`;
CREATE TABLE `userrolelink` (
  `user_id` INTEGER NOT NULL,
  `role_id` INTEGER NOT NULL,
  PRIMARY KEY (`user_id`, `role_id`),
  FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`)
);

-- Insert data into `permission`
INSERT INTO `permission` VALUES (1,'ALL');

-- Insert data into `role`
INSERT INTO `role` VALUES (1,'Administrator');

-- Insert data into `rolepermlink`
INSERT INTO `rolepermlink` VALUES (1,1);

-- Insert data into `user`
INSERT INTO `user` VALUES (1,'root', 'trevor-hartman@redwoods.edu','8B89A3273BB0A51B7416F606D94D0AE4','B7AABEDA3915D2674DE106E750A06255');

-- Insert data into `userrolelink`
INSERT INTO `userrolelink` VALUES (1,1);

-- Enable foreign key constraints (SQLite specific)
PRAGMA foreign_keys = ON;

-- Example query to match root admin user with its role.
-- SELECT * FROM user AS u
--     INNER JOIN userrolelink AS url ON u.user_id = url.user_id
--     INNER JOIN role AS r ON url.role_id = r.role_id
--     INNER JOIN rolepermlink AS rpl ON r.role_id = rpl.role_id
--     INNER JOIN permission AS p ON rpl.perm_id = p.perm_id;
-- -- 1|root|trevor-hartman@redwoods.edu|8B89A3273BB0A51B7416F606D94D0AE4|B7AABEDA3915D2674DE106E750A06255|1|1|1|Administrator|1|1|1|ALL