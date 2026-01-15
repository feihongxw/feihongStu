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

    public String getUtab() {
        return utab;
    }

    public void setUtab(String utab) {
        this.utab = utab;
    }

    @Column(nullable = false)
    private String utab;

    @Column(nullable = false)
    private String udescribe;

    @Column(nullable = false)
    private String ucontent;



    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private Date umodifytime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private Date uendtime;

    public String getUcontent() {
        return ucontent;
    }

    public void setUcontent(String ucontent) {
        this.ucontent = ucontent;
    }

    public Date getUendtime() {
        return uendtime;
    }

    public void setUendtime(Date uendtime) {
        this.uendtime = uendtime;
    }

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

