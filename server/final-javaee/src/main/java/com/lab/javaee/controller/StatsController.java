package com.lab.javaee.controller;

import com.lab.common.api.Result;
import com.lab.common.vo.StatsVO;
import com.lab.javaee.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/overview")
    public Result<StatsVO> overview() {
        return Result.ok(statsService.overview());
    }
}
