
--创建存储过程
delimiter $$
create procedure selectStuBySname(in name varchar(255))
begin
   select * from stu where sname=name;
end $$
delimiter ;
--调用1
call selectStuBySname('wangziyang3');
--调用2
set @name='wangziyang1';
call selectStuBySname1(@name);
--删除存储过程
drop procedure selectStuBySname;
--查看存储过程创建语句
show create procedure selectStuBySname;
------------------------------------------------------------------

delimiter $$
create procedure bakFull(in bakname varchar(50),in targetname varchar(50))
begin
    set @f=concat('create table ',@bakname,' as select * from ',@targetname);
    select @f;
    prepare stmtl from @f;
    execute stmtl;
end $$
delimiter ;
set @bakname='stu1';
set @targetname='stu';
call bakFull(@bakname,@targetname);

select * from stu1;
------------------------------------------------------------------

DROP TABLE IF EXISTS `grades`;
CREATE TABLE `grades` (
                          `id`  int NULL AUTO_INCREMENT,
                          `course_name` varchar(32) NOT NULL,
                          `avg` float DEFAULT NULL,
                          `min` float DEFAULT NULL,
                          `max` float DEFAULT NULL,
                          `lose` int(11) DEFAULT NULL,
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `score`;

CREATE TABLE `score` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT,
                         `course_name` varchar(32) DEFAULT NULL,
                         `student_num` int(11) DEFAULT NULL,
                         `score` float DEFAULT NULL,
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=131 DEFAULT CHARSET=utf8mb4;
select * from score;
/*Data for the table `score` */
insert into `score`(`id`,`course_name`,`student_num`,`score`)

values(1,'H5qianduan',1,84),(2,'javajichu',1,56),(3,'xuqiufenxi',1,42),(4,'daxueenglish',1,68),(5,'operatorxitong',1,56),(6,'edityuanli',1,65),(7,'softtest',1,34),(8,'Android',1,23),(9,'spring',1,78),(10,'mysql',1,96),(11,'vue.js',1,45),(12,'linux',1,96),(13,'hadoop',1,75),(14,'H5qianduan',2,52),(15,'javajichu',2,54),(16,'xuqiufenxi',2,45),(17,'daxueenglish',2,68),(18,'operatorxitong',2,79),(19,'edityuanli',2,35),(20,'softtest',2,89),(21,'Android',2,55),(22,'spring',2,66),(23,'mysql',2,89),(24,'vue.js',2,87),(25,'linux',2,43),(26,'hadoop',2,90),(27,'H5qianduan',3,24),(28,'javajichu',3,58),(29,'xuqiufenxi',3,30),(30,'daxueenglish',3,64),(31,'operatorxitong',3,89),(32,'edityuanli',3,21),(33,'softtest',3,47),(34,'Android',3,86),(35,'spring',3,35),(36,'mysql',3,88),(37,'vue.js',3,74),(38,'linux',3,38),(39,'hadoop',3,96),(40,'H5qianduan',4,55),(41,'javajichu',4,78),(42,'xuqiufenxi',4,94),(43,'daxueenglish',4,81),(44,'operatorxitong',4,68),(45,'edityuanli',4,70),(46,'softtest',4,56),(47,'Android',4,30),(48,'spring',4,79),(49,'mysql',4,99),(50,'vue.js',4,75),(51,'linux',4,32),(52,'hadoop',4,45),(53,'H5qianduan',5,84),(54,'javajichu',5,56),(55,'xuqiufenxi',5,42),(56,'daxueenglish',5,68),(57,'operatorxitong',5,47),(58,'edityuanli',5,65),(59,'softtest',5,34),(60,'Android',5,23),(61,'spring',5,78),(62,'mysql',5,96),(63,'vue.js',5,45),(64,'linux',5,96),(65,'hadoop',5,75),(66,'H5qianduan',6,84),(67,'javajichu',6,56),(68,'xuqiufenxi',6,42),(69,'daxueenglish',6,68),(70,'operatorxitong',6,47),(71,'edityuanli',6,65),(72,'softtest',6,34),(73,'Android',6,23),(74,'spring',6,78),(75,'mysql',6,96),(76,'vue.js',6,45),(77,'linux',6,96),(78,'hadoop',6,75),(79,'H5qianduan',7,84),(80,'javajichu',7,56),(81,'xuqiufenxi',7,42),(82,'daxueenglish',7,68),(83,'operatorxitong',7,47),(84,'edityuanli',7,65),(85,'softtest',7,38),(86,'Android',7,56),(87,'spring',7,45),(88,'mysql',7,82),(89,'vue.js',7,50),(90,'linux',7,96),(91,'hadoop',7,100),(92,'H5qianduan',8,45),(93,'javajichu',8,65),(94,'xuqiufenxi',8,35),(95,'daxueenglish',8,85),(96,'operatorxitong',8,69),(97,'edityuanli',8,56),(98,'softtest',8,78),(99,'Android',8,54),(100,'spring',8,56),(101,'mysql',8,52),(102,'vue.js',8,99),(103,'linux',8,100),(104,'hadoop',8,96),(105,'H5qianduan',9,78),(106,'javajichu',9,45),(107,'xuqiufenxi',9,86),(108,'daxueenglish',9,75),(109,'operatorxitong',9,12),(110,'edityuanli',9,53),(111,'softtest',9,68),(112,'Android',9,78),(113,'spring',9,24),(114,'mysql',9,78),(115,'vue.js',9,15),(116,'linux',9,96),(117,'hadoop',9,23),(118,'H5qianduan',10,98),(119,'javajichu',10,99),(120,'xuqiufenxi',10,96),(121,'daxueenglish',10,68),(122,'operatorxitong',10,65),(123,'edityuanli',10,78),(124,'softtest',10,89),(125,'Android',10,87),(126,'spring',10,78),(127,'mysql',10,35),(128,'vue.js',10,87),(129,'linux',10,78),(130,'hadoop',10,56);

select * from score;


/* Procedure structure for procedure `pro_test` */

DROP PROCEDURE IF EXISTS  `pro_test` ;

DELIMITER $$
CREATE  PROCEDURE `pro_test`()
BEGIN
    -- 需要定义接收游标数据的变量
    DECLARE done boolean DEFAULT 0;
    DECLARE v_avg float;-- 平均分
    DECLARE v_max INT;-- 最高分
    DECLARE v_min INT; -- 最低分
    DECLARE v_lose INT; -- 考试不及格的人数
    DECLARE v_courseName varchar(32); -- 课程名称
    -- 定义游标
    DECLARE cur1 CURSOR FOR SELECT course_name, avg(score) v_avg, MAX(score) v_max, MIN(score) v_min FROM score GROUP BY course_name;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;
    -- DECLARE CONTINUE HANDLER FOR SQLSTATE '02000' SET done = 1;
    -- 打开游标
    OPEN cur1;
    -- 开始循环
    REPEAT
            FETCH cur1 INTO v_courseName,v_avg,v_max,v_min;
        if done <1 or done >1 then
            SELECT COUNT(1) into v_lose FROM score WHERE v_courseName = course_name and score<60;
            INSERT INTO grades (course_name,avg,min,max,lose) VALUES(v_courseName,v_avg,v_max,v_min,v_lose);
        end if;
    UNTIL done = 1
        END REPEAT;
    -- 循环结束
    -- 关闭游标
    CLOSE cur1 ;
END $$
DELIMITER ;
select * from grades;
TRUNCATE TABLE grades;
drop procedure pro_test;
CALL pro_test();

SELECT course_name, avg(score) v_avg, MAX(score) v_max, MIN(score) v_min FROM score GROUP BY course_name




