package com.lzwq.offers_backend.dto;

import com.lzwq.offers_backend.entity.Question;
import lombok.Data;

@Data
public class QuestionDTO extends Question {
    private AnswerDTO answerDTO;
    private String answerContent;
    private String categoryName;
    private String questionTypeText;
}
