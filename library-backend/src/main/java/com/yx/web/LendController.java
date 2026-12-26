package com.yx.web;

import com.yx.common.DataInfo;
import com.yx.service.LendService;
import com.yx.web.dto.LendCreateRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lends")
public class LendController {

    private final LendService lendService;

    public LendController(LendService lendService) {
        this.lendService = lendService;
    }

    @PostMapping
    public DataInfo<Void> lend(@Valid @RequestBody LendCreateRequest req) {
        lendService.lendBooks(req.getReaderNumber(), req.getBookIds());
        return DataInfo.ok(null);
    }
}
