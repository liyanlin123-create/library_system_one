package com.yx.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LendReturnExceptionRequest {
    @NotNull(message = "id 不能为空")
    private Integer id;

    @NotNull(message = "bookId 不能为空")
    private Integer bookId;

    @NotNull(message = "backType 不能为空")
    private Integer backType;

    @NotBlank(message = "exceptRemarks 不能为空")
    private String exceptRemarks;
}

