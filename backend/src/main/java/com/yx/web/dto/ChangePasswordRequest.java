package com.yx.web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank(message = "oldPwd 不能为空")
    private String oldPwd;

    @NotBlank(message = "newPwd 不能为空")
    private String newPwd;
}

