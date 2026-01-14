--dql:数据库查询语言（DQL）
select * from stubak where sno=7 order by baktime desc;

select * from stubak  order by baktime desc;
select * from stubak  where qx='admin';
select * from rabbitmqlog  ;
select * from rabbitmqlog where rmsg="rabbitmqchongxinruduid5732981-31a1-40ed-982c-89865e8004f9" ;
select * from files;
delete from    files where file_name="mianshiya-public-master.zip";
SELECT VERSION();
select * from stu;
select * from stu where sno='1';

select 'stu',now(),'delete',t.* from stu t where sno=109;

select sz1,str1,sz2,str2,str3,str4,tname,type,baktime,str20 from bakall order by baktime desc;
select * from bakall order by baktime desc;
select * from img;
select sz1,str1,sz2,str2,str3,str4 from bakall;
select * from user;
select * from company;

select * from logs order by endtime desc;
select * from logs4 order by endtime desc;

select * from logs4 where id>30 limit 30;

select * from  sqls order by id desc;

select * from  sqls where type='select' and operator='feihong' order by  sqltime desc;
select * from stu order by sno desc;
delete from stu where sno='3434311';
select count(*) from stu;
select count(*) from stubak;


-----select * from files order by file_id desc;
select * from files where file_name='rttyx500h1.rar';
select * from files where owner_id=55;

delete from    files where file_id=17;
SHOW CREATE TABLE ustiem;

select * from ustiem order by umodifytime desc;


select count(*) from excel_data where name like '%Go%';
select * from excel_data where name ="Tanesha Block";
select * from excel_data where data_id ="470-64-2199_wangziyang";
select * from excel_data ;
select count(id) from excel_data;
select count(*) from excel_data;

delete from excel_data where id>100000;



show tables ;

