--数据库定义语言（DDL）
--数据定义语言DDL用来创建数据库中的各种对象，创建、删除、修改表的结构，比如表、视图、索引、同义词、聚簇等，简称DDL，
-- Data Denifition Language。代表关键字为create、drop、alter。和DML相比，DML是修改数据库表中的数据，而 DDL 是修改数据中表的结构。
cmd
mysql -uroot -p
feihongxw
    use stumanagement;


create database stumanagement;
drop database stumanagement;

CREATE TABLE IF NOT EXISTS stu (
    sno INT(255) NOT NULL AUTO_INCREMENT ,
    sname VARCHAR(255) NOT NULL ,
    sage INT(255) NOT NULL ,
    saddress VARCHAR(255) NOT NULL ,
    spwd VARCHAR(255) NOT NULL ,
    qx VARCHAR(255) NOT NULL ,
    PRIMARY KEY(sno)
)ENGINE=INNODB DEFAULT CHARSET=utf8;



CREATE TABLE IF NOT EXISTS user (
                                   id INT(255) NOT NULL AUTO_INCREMENT ,
                                   name VARCHAR(255) NOT NULL ,
                                   companyid int(255),
                                   PRIMARY KEY(id)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;
CREATE TABLE IF NOT EXISTS company (
                                       companyid INT(255) NOT NULL AUTO_INCREMENT ,
                                       companyname VARCHAR(255) NOT NULL ,

                                    PRIMARY KEY(companyid)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;


CREATE TABLE IF NOT EXISTS img (
                                      id int NOT NULL AUTO_INCREMENT,
                                      sno INT ,
                                      filename varchar(255),
                                      ifile mediumblob,
                                      operatime DATETIME,
                                      PRIMARY KEY(id)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS stubak (
    id NOT NULL AUTO_INCREMENT,
    sno INT(255) NOT NULL AUTO_INCREMENT ,
    sname VARCHAR(255) NOT NULL ,
    sage INT(255) NOT NULL ,
    saddress VARCHAR(255) NOT NULL ,
    spwd VARCHAR(255) NOT NULL ,
    qx VARCHAR(255) NOT NULL ,
    baktime DATETIME,
    type VARCHAR(255) NOT NULL,
    PRIMARY KEY(id)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS logs (
    id int NULL AUTO_INCREMENT,
    tname VARCHAR(255) NOT NULL  ,
    tid int,
    describes VARCHAR(255)  ,
    sqls VARCHAR(20000)  ,
    starttime DATETIME,
    endtime DATETIME,
    usetime bigint,
    type VARCHAR(255),
    classpaths VARCHAR(500),
    operator VARCHAR(500),
    PRIMARY KEY(id)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;


CREATE TABLE IF NOT EXISTS logs4 (
                                    id int NULL AUTO_INCREMENT,
                                    tname VARCHAR(255) NOT NULL  ,
                                    tid int,
                                    describes VARCHAR(255)  ,
                                    sqls VARCHAR(20000)  ,
                                    starttime DATETIME,
                                    endtime DATETIME,
                                    usetime bigint,
                                    type VARCHAR(255),
                                    classpaths VARCHAR(500),
                                    operator VARCHAR(500),
                                    PRIMARY KEY(id)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;


CREATE TABLE IF NOT EXISTS sqls (
     id int(255) not NULL AUTO_INCREMENT,
     logid int(255) ,
     sqldesc VARCHAR(21000) NOT NULL ,
     sqltime DATETIME,
     type VARCHAR(255) NOT NULL,
     operator VARCHAR(255),
     PRIMARY KEY(id)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS bakall (
                                      id int NOT NULL AUTO_INCREMENT,
                                      tname VARCHAR(255) ,
                                      baktime DATETIME,
                                      type VARCHAR(255) NOT NULL,
                                      str1 VARCHAR(255) ,
                                      str2 VARCHAR(255) ,
                                      str3 VARCHAR(255) ,
                                      str4 VARCHAR(255) ,
                                      str5 VARCHAR(255) ,
                                      str6 VARCHAR(255) ,
                                      str7 VARCHAR(255) ,
                                      str8 VARCHAR(255) ,
                                      str9 VARCHAR(255) ,
                                      str10  VARCHAR(255) ,
                                      str11  VARCHAR(255) ,
                                      str12  VARCHAR(255) ,
                                      str13  VARCHAR(255) ,
                                      str14  VARCHAR(255) ,
                                      str15  VARCHAR(255) ,
                                      str16  VARCHAR(255) ,
                                      str17  VARCHAR(255) ,
                                      str18  VARCHAR(255) ,
                                      str19  VARCHAR(255) ,
                                      str20  VARCHAR(255) ,
                                      time1  DATETIME,
                                      time2  DATETIME,
                                      time3  DATETIME,
                                      time4  DATETIME,
                                      time5  DATETIME,
                                      time6  DATETIME,
                                      time7  DATETIME,
                                      time8  DATETIME,
                                      time9  DATETIME,
                                      time10 DATETIME,
                                      sz1 int,
                                      sz2 int,
                                      sz3 int,
                                      sz4 int,
                                      sz5 int,
                                      sz6 int,
                                      sz7 int,
                                      sz8 int,
                                      sz9 int,
                                      sz10 int ,
                                      mediumblob1  mediumblob,
                                      mediumblob2  mediumblob,
                                      longblob1     longblob,
                                      longblob2     longblob,
                                      text1  text ,
                                      text2  text ,
                                      mediumtext1  mediumtext,
                                      mediumtext2  mediumtext,
                                      longtext1  longtext ,
                                      longtext2  longtext ,
                                      PRIMARY KEY(id)
)ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;
----------------------------------------------------
database demo;
CREATE TABLE IF NOT EXISTS stu1(
    sno INT(255) NOT NULL AUTO_INCREMENT ,
    sname VARCHAR(255) NOT NULL ,
    sage INT(255) NOT NULL ,
    saddress VARCHAR(255) NOT NULL ,
    spwd VARCHAR(255) NOT NULL ,
    PRIMARY KEY(sno)
)ENGINE=INNODB DEFAULT CHARSET=utf8;
alter table img add column filename varchar(255);
drop table stu1;
delete from stu1;
alter table stubak add column qx VARCHAR(255);
alter  table stu add column
alter table stu1 modify column test2 int;
alter table stu1 change test2 testn int(111);
alter table stu1 drop  testn ;
--
alter table stu1 add wang1 int(22),add wang2 int(22);

-- 设置自动增长列的初始值
alter table stu1 auto_increment=1001;



CREATE TABLE IF NOT EXISTS rabbitmqlog (
    rid int NOT NULL AUTO_INCREMENT,
    rmsg  varchar(255),
    rstatus varchar(255),
    rqueue varchar(255),
    PRIMARY KEY(rid)
    )ENGINE=INNODB auto_increment=1 DEFAULT CHARSET=utf8;



--上传下载表
drop table  files;
CREATE TABLE files (
                       file_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文件ID，主键，自增',
                       file_name VARCHAR(255) NOT NULL COMMENT '文件名称',
                       file_size BIGINT NOT NULL COMMENT '文件大小（字节）',
                       file_path VARCHAR(512) COMMENT '文件存储路径（可选）',
                       file_type VARCHAR(100) COMMENT '文件类型/MIME类型（可选）',
                       upload_time DATETIME  COMMENT '上传时间',
                       last_modified DATETIME COMMENT '最后修改时间',
                       md5_hash VARCHAR(32) COMMENT '文件MD5哈希值（可选，用于校验）',
                       owner_id INT COMMENT '文件所有者ID（可选）',
                       is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除标志：0-未删除，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件信息表';
--记录操作耗时表
drop table ustiem;
CREATE TABLE ustiem (
                        uid BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID，主键，自增',
                        utype VARCHAR(255) NOT NULL COMMENT '类型',
                        udescribe VARCHAR(255) NOT NULL COMMENT '描述',
                        umodifytime DATETIME COMMENT '修改时间',
                        usehs INT COMMENT '耗时，ms'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作耗时表';


--excel 导入导出表
drop table excel_data;
CREATE TABLE `excel_data` (
                              `id` bigint NOT NULL AUTO_INCREMENT,
                              `name` varchar(255) DEFAULT NULL,
                              `data_id` varchar(100) DEFAULT NULL,
                              `address` varchar(255) DEFAULT NULL,
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `uk_data_id` (`data_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

