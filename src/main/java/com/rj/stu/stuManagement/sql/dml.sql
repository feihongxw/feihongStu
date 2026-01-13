--数据库操作语言（DML）

--用户通过它可以实现对数据库的基本操作。简称DML，Data Manipulation Language。代表关键字为insert、delete 、update。

delete  from stu   where sno>=200;

update stu set spwd='EFG@AB' where sno in(1,2);
update stu set qx='admin' where sno in(1);

insert into user (name,companyid) values("刘德华",1),("黎明",1),("张学友",2),("郭富城",2),("周华健",2);

insert into company (companyname) values("华为"),("大疆");


insert into stu (sno, sname, sage, saddress, spwd,qx)  values (2,"wangziyang",22,"sdsdsds",123456,"admin");