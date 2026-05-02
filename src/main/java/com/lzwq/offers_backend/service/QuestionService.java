package com.lzwq.offers_backend.service;

import com.lzwq.offers_backend.common.PageResult;
import com.lzwq.offers_backend.dto.QuestionDTO;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface QuestionService {
    List<QuestionDTO> getAllQuestions();

    Optional<QuestionDTO> getQuestionById(Long id);

    List<QuestionDTO> getQuestionsByCategoryId(Long categoryId);

    List<QuestionDTO> getQuestionsByDifficulty(Integer difficulty);

    List<QuestionDTO> getQuestionsByCategoryIdAndDifficulty(Long categoryId, Integer difficulty);

    List<QuestionDTO> searchQuestions(String keyword);

    com.lzwq.offers_backend.entity.Question createQuestion(QuestionDTO questionDTO);

    com.lzwq.offers_backend.entity.Question updateQuestion(Long id, QuestionDTO questionDTO);

    void deleteQuestion(Long id);

    void incrementViewCount(Long id);

    void batchIncrementViewCount(Long id, int count);

    PageResult<QuestionDTO> getQuestionsByKeyword(String keyword, Long categoryId, String questionType, Integer difficulty, int pageNum, int pageSize);

    long getQuestionCount();

    Map<Integer, Long> getDifficultyStatistics();

    List<QuestionDTO> getRecentQuestions(int limit);
}
