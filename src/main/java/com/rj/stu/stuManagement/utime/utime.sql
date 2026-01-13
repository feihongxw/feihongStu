CREATE TABLE ustiem (
                        uid BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID，主键，自增',
                        utype VARCHAR(255) NOT NULL COMMENT '类型',
                        udescribe VARCHAR(255) NOT NULL COMMENT '描述',
                        umodifytime DATETIME COMMENT '修改时间',
                        usehs INT COMMENT '耗时，ms'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作耗时表';

drop table ustiem;
select * from ustiem;