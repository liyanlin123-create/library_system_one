package com.yx.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class LendCreateRequest {

    @NotBlank(message = "readerNumber 不能为空")
    private String readerNumber;

    @NotEmpty(message = "bookIds 不能为空")
    private List<Integer> bookIds;
}
