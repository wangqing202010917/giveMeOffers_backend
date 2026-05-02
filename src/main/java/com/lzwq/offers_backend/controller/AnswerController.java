package com.lzwq.offers_backend.controller;

import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.entity.Answer;
import com.lzwq.offers_backend.service.AnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {
    
    @Autowired
    private AnswerService answerService;
    
    // 根据问题ID获取答案列表
    @GetMapping("/question/{questionId}")
    public Result<List<Answer>> getAnswersByQuestionId(@PathVariable Long questionId) {
        List<Answer> answers = answerService.getAnswersByQuestionId(questionId);
        return Result.success(answers);
    }
    
    // 根据ID获取答案
    @GetMapping("/{id}")
    public Result<Answer> getAnswerById(@PathVariable Long id) {
        return answerService.getAnswerById(id)
                .map(Result::success)
                .orElse(Result.error("答案不存在"));
    }
    
    // 创建答案
    @PostMapping
    public Result<Answer> createAnswer(@RequestBody Answer answer) {
        Answer createdAnswer = answerService.createAnswer(answer);
        return Result.success(createdAnswer);
    }
    
    // 更新答案
    @PutMapping("/{id}")
    public Result<Answer> updateAnswer(@PathVariable Long id, @RequestBody Answer answer) {
        Answer updatedAnswer = answerService.updateAnswer(id, answer);
        if (updatedAnswer != null) {
            return Result.success(updatedAnswer);
        } else {
            return Result.error("答案不存在");
        }
    }
    
    // 删除答案
    @DeleteMapping("/{id}")
    public Result<Void> deleteAnswer(@PathVariable Long id) {
        answerService.deleteAnswer(id);
        return Result.success();
    }
}
