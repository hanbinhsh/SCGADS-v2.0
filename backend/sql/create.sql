-- 创建数据库
CREATE DATABASE IF NOT EXISTS aiplatformdb DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE aiplatformdb;

CREATE USER 'aipadmin'@'%' IDENTIFIED BY '114514';
GRANT ALL PRIVILEGES ON aiplatformdb.* TO 'aipadmin'@'%' WITH GRANT OPTION;

DROP TABLE IF EXISTS `file_hash_reference`;
DROP TABLE IF EXISTS `task_files`;
DROP TABLE IF EXISTS `task`;
DROP TABLE IF EXISTS `sys_log`;
DROP TABLE IF EXISTS `model`;
DROP TABLE IF EXISTS `algorithm`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `company`;
DROP TABLE IF EXISTS `encryption_keys`;


-- 2.1 加密密钥表
CREATE TABLE `encryption_keys` (
    `id` INT AUTO_INCREMENT PRIMARY KEY             COMMENT '主键ID',
    `aes_key` VARCHAR(64) NOT NULL                  COMMENT 'AES密钥(64字符)',
    `iv` VARCHAR(24) NOT NULL                       COMMENT 'IV向量(24字符)'
);
INSERT INTO encryption_keys (aes_key, iv) VALUES ('a3e4f5d6789c12b4567890abcdef1234', '112233445566778899aabbcc');

-- 2.2 公司表
CREATE TABLE `company` (
    `company_id` INT AUTO_INCREMENT PRIMARY KEY     NOT NULL COMMENT '公司ID',
    `company_name` VARCHAR(255) UNIQUE              NOT NULL COMMENT '公司名称',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP        COMMENT '创建时间'
);

-- 2.3 用户表
CREATE TABLE `sys_user`(
    `user_id` INT AUTO_INCREMENT PRIMARY KEY        NOT NULL COMMENT '用户ID',
    `user_name` VARCHAR(20) UNIQUE                  NOT NULL COMMENT '用户名',
    `psw` VARCHAR(64)                               NOT NULL COMMENT '用户密码(SHA256)',
    `email` VARCHAR(32) UNIQUE                      NOT NULL COMMENT '电子邮件',
    `is_admin` BOOLEAN DEFAULT FALSE                NOT NULL COMMENT '是否是管理员',
    `phone` VARCHAR(32) UNIQUE                      NOT NULL COMMENT '电话号码',
    `avatar` LONGBLOB                                        COMMENT '用户头像',
    `company_id` INT                                         COMMENT '所属公司ID',
    `is_verified` BOOLEAN DEFAULT FALSE             NOT NULL COMMENT '是否验证通过',
    FOREIGN KEY (`company_id`) REFERENCES `company`(`company_id`) ON DELETE SET NULL
);


-- 3.1 算法表
CREATE TABLE `algorithm` (
    `algorithm_id` INT AUTO_INCREMENT PRIMARY KEY                COMMENT '算法ID ',
    `algorithm_name` VARCHAR(255)                       NOT NULL COMMENT '算法名称 ',
    `algorithm_type` VARCHAR(100)                       NOT NULL COMMENT '算法类型 ', -- 约定格式：(annotation/training/denoising):(multi/single/deno)
    `predict_file_path` TEXT                            NOT NULL COMMENT '预测文件存储路径',
    `train_file_path` TEXT                              NOT NULL COMMENT '训练文件存储路径',
    `figure_path` TEXT                                           COMMENT '模型架构图路径',
    `default_parameters` TEXT                                    COMMENT '默认参数',
    `remark` TEXT                                                COMMENT '备注',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP   NOT NULL COMMENT '创建时间',
    `user_name` varchar(20)                                      COMMENT '用户名',
    `company_name` VARCHAR(255)                                  COMMENT '公司名',
    `pretrain_model` boolean default false              NOT NULL COMMENT '是否支持预训练'
);

INSERT INTO algorithm (algorithm_name, algorithm_type, predict_file_path, train_file_path, figure_path, default_parameters, pretrain_model) VALUES
    ('scLTH', 'multi', 'b', 'c', 'model.png', 'n_epochs:96,dropout:0.05', true),
    ('scMoAnno', 'single', 'b', 'c', 'model.png', 'n_epochs:96', false);


-- 3.2 模型表
CREATE TABLE `model` (
    `model_id` INT AUTO_INCREMENT PRIMARY KEY         COMMENT '模型ID',
    `algorithm_id` INT                    NOT NULL    COMMENT '所属算法ID',
    `model_name` VARCHAR(255)                         COMMENT '模型实例名称',
    `model_path` TEXT                     NOT NULL    COMMENT '模型存储路径',
    `parameter` TEXT 								  COMMENT '模型参数配置',
    `extract_labels` TEXT                 NOT NULL    COMMENT '标签映射存储路径',
    `pretrain_model_path` TEXT                        COMMENT '预训练模型存储路径。此参数为空，则表示此模型不存在预训练模型',
    `base_model` INT default 0                        COMMENT '如果不预训练，选择的预训练模型ID，为-1则说明选择了重新预训练',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '训练完成时间',
    `creator_id` INT                                  COMMENT '训练者ID',
    FOREIGN KEY (`algorithm_id`) REFERENCES `algorithm`(`algorithm_id`),
    FOREIGN KEY (`creator_id`) REFERENCES `sys_user`(`user_id`)
);

-- 4.1 任务表
drop table if exists `task_files`;
drop table if exists `task`;
CREATE TABLE `task`(
    `task_id` INT AUTO_INCREMENT PRIMARY KEY        NOT NULL COMMENT '任务ID',
    `task_name` VARCHAR(50) UNIQUE                  NOT NULL COMMENT '任务名',
    `start_time` DATETIME                           NOT NULL COMMENT '开始时间',
    `end_time` DATETIME                                      COMMENT '结束时间',
    `status` TINYINT DEFAULT 0                      NOT NULL COMMENT '状态',
    `details` TEXT                                           COMMENT '详情',
    `uploader_id` INT                               NOT NULL COMMENT '上传者ID',
    `type` VARCHAR(30)                              NOT NULL COMMENT '任务类型', -- 约定格式：(annotation/training/denoising):(multi/single/deno)
    `parameters` TEXT                                        COMMENT '任务参数',
    `algorithm_id` INT                              NOT NULL COMMENT '算法ID',
    `re_pretrain` bool                                       COMMENT '重新预训练',
	`pretrain_model_id` INT                                  COMMENT '预训练模型ID，如果选择了支持预训练算法而未选择重新预训练模型，使用此ID指向（必选）（训练时有效）', 
    `model_id` INT                                    		 COMMENT '训练模型ID（预测时有效，否则为0）',
    FOREIGN KEY (`uploader_id`) REFERENCES `sys_user`(`user_id`),
    FOREIGN KEY (`algorithm_id`) REFERENCES `algorithm`(`algorithm_id`)
);

-- 4.2 任务文件表
drop table if exists `task_files`;
create table `task_files`(
  `file_id` int AUTO_INCREMENT PRIMARY KEY  	NOT NULL	COMMENT '文件ID',
  `scRNA_seq_file` varchar(100) 							COMMENT 'scRNA-seq文件名',
  `scATAC_seq_file` varchar(100) 							COMMENT 'scATAC-seq文件名',
  `Tag_file` varchar(100) 									COMMENT 'Tag文件名',
  `task_name` varchar(20)                       NOT NULL    COMMENT '任务名',
  FOREIGN KEY (`task_name`) REFERENCES task(`task_name`)
);

-- 4.3 文件哈希引用表
CREATE TABLE `file_hash_reference` (
    `hash` VARCHAR(64)                              COMMENT '文件哈希值',
    `file_name` VARCHAR(255) PRIMARY KEY   NOT NULL COMMENT '文件名',
    `reference_count` INT DEFAULT 1        NOT NULL COMMENT '引用计数'
);

-- 4.4 日志表
CREATE TABLE `sys_log` (
    `log_id` INT AUTO_INCREMENT PRIMARY KEY         NOT NULL COMMENT '日志ID',
    `user_id` INT                                   NOT NULL COMMENT '用户ID',
    `action` VARCHAR(255)                           NOT NULL COMMENT '操作内容',
    `importance` INT                                NOT NULL COMMENT '重要性',
    `timestamp` DATETIME DEFAULT CURRENT_TIMESTAMP  NOT NULL COMMENT '时间戳',
    FOREIGN KEY (`user_id`) REFERENCES `sys_user`(`user_id`)
);

-- 5. 触发器 (Triggers)
DELIMITER $$

-- 5.1 用户密码加密
DROP TRIGGER IF EXISTS before_user_insert $$
CREATE TRIGGER before_user_insert
BEFORE INSERT ON `sys_user`
FOR EACH ROW
BEGIN
  SET NEW.psw = SHA2(NEW.psw, 256);
END;
$$

-- 5.2 删除算法时级联删除任务和下属模型
DROP TRIGGER IF EXISTS before_delete_algorithm $$
CREATE TRIGGER before_delete_algorithm
BEFORE DELETE ON `algorithm`
FOR EACH ROW
BEGIN
    DELETE FROM `task` WHERE algorithm_id = OLD.algorithm_id;
    DELETE FROM `model` WHERE algorithm_id = OLD.algorithm_id;
END;
$$

-- 5.3 删除公司时解除用户绑定
DROP TRIGGER IF EXISTS before_delete_company $$
CREATE TRIGGER before_delete_company
BEFORE DELETE ON `company`
FOR EACH ROW
BEGIN
    UPDATE `sys_user` SET company_id = NULL WHERE company_id = OLD.company_id;
END;
$$

-- 5.4 删除用户时级联清理
DROP TRIGGER IF EXISTS before_delete_user $$
CREATE TRIGGER before_delete_user
BEFORE DELETE ON `sys_user`
FOR EACH ROW
BEGIN
    DELETE FROM `task` WHERE uploader_id = OLD.user_id;
    DELETE FROM `sys_log` WHERE user_id = OLD.user_id;
    -- 将该用户创建的模型创建者置空
    UPDATE `model` SET creator_id = NULL WHERE creator_id = OLD.user_id;
END;
$$

CREATE TRIGGER `trg_sync_algo_company` 
AFTER UPDATE ON `sys_user` FOR EACH ROW
BEGIN
    -- 声明变量存储公司名
    DECLARE new_company_name VARCHAR(255);

    -- 只有当 company_id 发生变化时才执行逻辑
    IF (NEW.company_id <=> OLD.company_id) = 0 THEN
        
        -- 1. 查询新的公司名称
        -- 注意：如果 company_id 被清空(NULL)，则公司名也设为 NULL 或空字符串
        IF NEW.company_id IS NOT NULL THEN
            SELECT company_name INTO new_company_name 
            FROM company 
            WHERE company_id = NEW.company_id;
        ELSE
            SET new_company_name = NULL;
        END IF;

        -- 2. 更新 algorithm 表
        -- 条件：user_name 匹配当前更新的用户
        UPDATE algorithm 
        SET company_name = new_company_name 
        WHERE user_name = NEW.user_name;
        
    END IF;
END$$

DROP TRIGGER IF EXISTS `trg_before_delete_task`$$
CREATE TRIGGER `trg_before_delete_task`
BEFORE DELETE ON `task`
FOR EACH ROW
BEGIN
    -- 在删除主任务之前，根据任务名删除关联的文件记录
    DELETE FROM `task_files` WHERE `task_name` = OLD.task_name;
END$$

DELIMITER ;
