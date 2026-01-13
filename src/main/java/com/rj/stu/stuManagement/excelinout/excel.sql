select * from excel_data;

select count(id) from excel_data;



CREATE TABLE `excel_data` (
                              `id` bigint NOT NULL AUTO_INCREMENT,
                              `name` varchar(255) DEFAULT NULL,
                              `data_id` varchar(255) DEFAULT NULL,
                              `address` varchar(255) DEFAULT NULL,
                              PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
drop table excel_data;
