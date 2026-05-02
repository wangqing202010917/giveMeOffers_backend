package com.lzwq.offers_backend.controller;

import com.lzwq.offers_backend.common.PageResult;
import com.lzwq.offers_backend.common.RedisUtils;
import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.dto.QuestionDTO;
import com.lzwq.offers_backend.entity.Question;
import com.lzwq.offers_backend.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    @Autowired
    private QuestionService questionService;

    @Autowired
    private RedisUtils redisUtils;

    @GetMapping
    public Result<List<QuestionDTO>> getAllQuestions() {
        return Result.success(questionService.getAllQuestions());
    }

    @GetMapping("/{id}")
    public Result<QuestionDTO> getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id)
                .map(question -> {
                    redisUtils.increment(RedisUtils.VIEW_COUNT_PREFIX + id);
                    return Result.success(question);
                })
                .orElse(Result.error("题目不存在"));
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<QuestionDTO>> getQuestionsByCategoryId(@PathVariable Long categoryId) {
        return Result.success(questionService.getQuestionsByCategoryId(categoryId));
    }

    @GetMapping("/difficulty/{difficulty}")
    public Result<List<QuestionDTO>> getQuestionsByDifficulty(@PathVariable Integer difficulty) {
        return Result.success(questionService.getQuestionsByDifficulty(difficulty));
    }

    @GetMapping("/category/{categoryId}/difficulty/{difficulty}")
    public Result<List<QuestionDTO>> getQuestionsByCategoryIdAndDifficulty(@PathVariable Long categoryId, @PathVariable Integer difficulty) {
        return Result.success(questionService.getQuestionsByCategoryIdAndDifficulty(categoryId, difficulty));
    }

    @GetMapping("/search")
    public Result<List<QuestionDTO>> searchQuestions(@RequestParam String keyword) {
        return Result.success(questionService.searchQuestions(keyword));
    }

    @PostMapping
    public Result<Question> createQuestion(@RequestBody QuestionDTO questionDTO) {
        return Result.success(questionService.createQuestion(questionDTO));
    }

    @PutMapping("/{id}")
    public Result<Question> updateQuestion(@PathVariable Long id, @RequestBody QuestionDTO questionDTO) {
        Question updatedQuestion = questionService.updateQuestion(id, questionDTO);
        return updatedQuestion != null ? Result.success(updatedQuestion) : Result.error("题目不存在");
    }

    @PutMapping
    public Result<Question> updateQuestionCompat(@RequestBody QuestionDTO questionDTO) {
        if (questionDTO.getId() == null) {
            return Result.error("缺少题目ID");
        }
        return updateQuestion(questionDTO.getId(), questionDTO);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<PageResult<QuestionDTO>> getQuestionList(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false, defaultValue = "1") int pageNum,
            @RequestParam(required = false, defaultValue = "10") int pageSize) {
        return Result.success(questionService.getQuestionsByKeyword(keyword, categoryId, questionType, difficulty, pageNum, pageSize));
    }
}
