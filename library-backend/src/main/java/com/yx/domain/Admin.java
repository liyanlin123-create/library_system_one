package com.yx.domain;

/**
 * 管理员
 */

import lombok.Data;
@Data
public class Admin {
    private Integer id;
    private String username;
    private String password;
    private Integer adminType;
}
