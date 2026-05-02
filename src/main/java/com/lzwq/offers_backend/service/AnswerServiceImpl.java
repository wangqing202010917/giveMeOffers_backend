package com.lzwq.offers_backend.service;

import com.lzwq.offers_backend.entity.Answer;
import com.lzwq.offers_backend.entity.Question;
import com.lzwq.offers_backend.repository.AnswerRepository;
import com.lzwq.offers_backend.repository.QuestionRepository;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class AnswerServiceImpl implements AnswerService {
    
    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private QuestionRepository questionRepository;
    
    @Override
    public List<Answer> getAnswersByQuestionId(Long questionId) {
        QueryWrapper<Answer> wrapper = new QueryWrapper<>();
        wrapper.eq("question_id", questionId);
        return answerRepository.selectList(wrapper);
    }
    
    @Override
    public Optional<Answer> getAnswerById(Long id) {
        Answer answer = answerRepository.selectById(id);
        return Optional.ofNullable(answer);
    }
    
    @Override
    @Transactional
    public Answer createAnswer(Answer answer) {
        answerRepository.insert(answer);
        touchQuestion(answer.getQuestionId());
        return answer;
    }
    
    @Override
    @Transactional
    public Answer updateAnswer(Long id, Answer answer) {
        Answer existingAnswer = answerRepository.selectById(id);
        if (existingAnswer != null) {
            existingAnswer.setContent(answer.getContent());
            answerRepository.updateById(existingAnswer);
            touchQuestion(existingAnswer.getQuestionId());
            return existingAnswer;
        }
        return null;
    }
    
    @Override
    @Transactional
    public void deleteAnswer(Long id) {
        Answer existingAnswer = answerRepository.selectById(id);
        answerRepository.deleteById(id);
        if (existingAnswer != null) {
            touchQuestion(existingAnswer.getQuestionId());
        }
    }

    private void touchQuestion(Long questionId) {
        if (questionId == null) {
            return;
        }
        questionRepository.update(null, new UpdateWrapper<Question>().eq("id", questionId).set("update_time", new Date()));
    }
}
