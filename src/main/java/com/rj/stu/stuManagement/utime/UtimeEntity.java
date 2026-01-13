package com.rj.stu.stuManagement.utime;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "ustiem")
public class UtimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long uid;

    @Column(nullable = false)
    private String utype;

    @Column(nullable = false)
    private String udescribe;



    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private Date umodifytime;

    private Integer usehs;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getUtype() {
        return utype;
    }

    public void setUtype(String utype) {
        this.utype = utype;
    }

    public String getUdescribe() {
        return udescribe;
    }

    public void setUdescribe(String udescribe) {
        this.udescribe = udescribe;
    }

    public Date getUmodifytime() {
        return umodifytime;
    }

    public void setUmodifytime(Date umodifytime) {
        this.umodifytime = umodifytime;
    }

    public Integer getUsehs() {
        return usehs;
    }

    public void setUsehs(Integer usehs) {
        this.usehs = usehs;
    }
}

