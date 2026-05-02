package com.lzwq.offers_backend.service;

import com.lzwq.offers_backend.entity.Answer;

import java.util.List;
import java.util.Optional;

public interface AnswerService {
    
    // 根据问题ID获取答案列表
    List<Answer> getAnswersByQuestionId(Long questionId);
    
    // 根据ID获取答案
    Optional<Answer> getAnswerById(Long id);
    
    // 创建答案
    Answer createAnswer(Answer answer);
    
    // 更新答案
    Answer updateAnswer(Long id, Answer answer);
    
    // 删除答案
    void deleteAnswer(Long id);
}
