package com.yx.web.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class LendReturnRequest {
    @NotEmpty(message = "lendIds 不能为空")
    private List<Integer> lendIds;

    @NotEmpty(message = "bookIds 不能为空")
    private List<Integer> bookIds;
}

