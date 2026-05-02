package com.lzwq.offers_backend.controller;

import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.service.CategoryService;
import com.lzwq.offers_backend.service.QuestionService;
import com.lzwq.offers_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("questionCount", questionService.getQuestionCount());
        statistics.put("userCount", userService.getUserCount());
        statistics.put("categoryCount", categoryService.getCategoryCount());
        statistics.put("difficultyStats", questionService.getDifficultyStatistics());
        statistics.put("recentQuestions", questionService.getRecentQuestions(5));
        return Result.success(statistics);
    }
}
