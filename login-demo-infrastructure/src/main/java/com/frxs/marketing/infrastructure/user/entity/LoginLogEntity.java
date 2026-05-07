package com.frxs.marketing.infrastructure.user.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@Table(name = "sys_login_log")
public class LoginLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(length = 45)
    private String ip;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 255)
    private String reason;

    @Column(name = "create_time")
    private Date createTime;
}
