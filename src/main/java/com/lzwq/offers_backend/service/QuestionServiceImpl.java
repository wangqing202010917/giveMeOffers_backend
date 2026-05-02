package com.lzwq.offers_backend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzwq.offers_backend.common.PageResult;
import com.lzwq.offers_backend.dto.AnswerDTO;
import com.lzwq.offers_backend.dto.QuestionDTO;
import com.lzwq.offers_backend.entity.Answer;
import com.lzwq.offers_backend.entity.Category;
import com.lzwq.offers_backend.entity.Favorite;
import com.lzwq.offers_backend.entity.Question;
import com.lzwq.offers_backend.repository.AnswerRepository;
import com.lzwq.offers_backend.repository.CategoryRepository;
import com.lzwq.offers_backend.repository.FavoriteRepository;
import com.lzwq.offers_backend.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class QuestionServiceImpl implements QuestionService {
    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Override
    public List<QuestionDTO> getAllQuestions() {
        return toDtos(questionRepository.selectList(null));
    }

    @Override
    public Optional<QuestionDTO> getQuestionById(Long id) {
        return Optional.ofNullable(questionRepository.selectById(id)).map(this::toDto);
    }

    @Override
    public List<QuestionDTO> getQuestionsByCategoryId(Long categoryId) {
        return toDtos(questionRepository.selectList(new QueryWrapper<Question>().eq("category_id", categoryId)));
    }

    @Override
    public List<QuestionDTO> getQuestionsByDifficulty(Integer difficulty) {
        return toDtos(questionRepository.selectList(new QueryWrapper<Question>().eq("difficulty", difficulty)));
    }

    @Override
    public List<QuestionDTO> getQuestionsByCategoryIdAndDifficulty(Long categoryId, Integer difficulty) {
        return toDtos(questionRepository.selectList(new QueryWrapper<Question>().eq("category_id", categoryId).eq("difficulty", difficulty)));
    }

    @Override
    public List<QuestionDTO> searchQuestions(String keyword) {
        QueryWrapper<Question> wrapper = new QueryWrapper<>();
        applyKeywordFilter(wrapper, keyword);
        return toDtos(questionRepository.selectList(wrapper));
    }

    @Override
    @Transactional
    public Question createQuestion(QuestionDTO questionDTO) {
        Question question = new Question();
        question.setTitle(questionDTO.getTitle());
        question.setContent(questionDTO.getContent());
        question.setDifficulty(questionDTO.getDifficulty());
        question.setQuestionType(resolveQuestionType(questionDTO));
        question.setCategoryId(questionDTO.getCategoryId());
        question.setViewCount(0);
        question.setFavoriteCount(0);
        questionRepository.insert(question);
        upsertAnswer(question.getId(), questionDTO.getAnswerDTO());
        return question;
    }

    @Override
    @Transactional
    public Question updateQuestion(Long id, QuestionDTO questionDTO) {
        Question existingQuestion = questionRepository.selectById(id);
        if (existingQuestion == null) {
            return null;
        }
        existingQuestion.setTitle(questionDTO.getTitle());
        existingQuestion.setContent(questionDTO.getContent());
        existingQuestion.setDifficulty(questionDTO.getDifficulty());
        existingQuestion.setQuestionType(resolveQuestionType(questionDTO));
        existingQuestion.setCategoryId(questionDTO.getCategoryId());
        questionRepository.updateById(existingQuestion);
        upsertAnswer(id, questionDTO.getAnswerDTO());
        return existingQuestion;
    }

    @Override
    @Transactional
    public void deleteQuestion(Long id) {
        answerRepository.delete(new QueryWrapper<Answer>().eq("question_id", id));
        favoriteRepository.delete(new QueryWrapper<Favorite>().eq("question_id", id));
        questionRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        questionRepository.update(null, new UpdateWrapper<Question>().eq("id", id).setSql("view_count = view_count + 1"));
    }

    @Override
    @Transactional
    public void batchIncrementViewCount(Long id, int count) {
        questionRepository.update(null, new UpdateWrapper<Question>().eq("id", id).setSql("view_count = view_count + " + count));
    }

    @Override
    public PageResult<QuestionDTO> getQuestionsByKeyword(String keyword, Long categoryId, String questionType, Integer difficulty, int pageNum, int pageSize) {
        Page<Question> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Question> wrapper = new QueryWrapper<>();
        applyKeywordFilter(wrapper, keyword);
        if (categoryId != null && categoryId > 0) {
            wrapper.eq("category_id", categoryId);
        }
        applyQuestionTypeFilter(wrapper, questionType);
        if (difficulty != null) {
            wrapper.eq("difficulty", difficulty);
        }
        wrapper.orderByDesc("update_time");

        Page<Question> questionPage = questionRepository.selectPage(page, wrapper);
        List<Question> questions = questionPage.getRecords();
        if (questions.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), questionPage.getTotal(), pageNum, pageSize);
        }
        return new PageResult<>(toDtos(questions), questionPage.getTotal(), pageNum, pageSize);
    }

    @Override
    public long getQuestionCount() {
        return questionRepository.selectCount(null);
    }

    @Override
    public Map<Integer, Long> getDifficultyStatistics() {
        Map<Integer, Long> result = new HashMap<>();
        for (int difficulty = 1; difficulty <= 3; difficulty++) {
            Number count = questionRepository.selectCount(new QueryWrapper<Question>().eq("difficulty", difficulty));
            result.put(difficulty, count.longValue());
        }
        return result;
    }

    @Override
    public List<QuestionDTO> getRecentQuestions(int limit) {
        return toDtos(questionRepository.selectList(new QueryWrapper<Question>().orderByDesc("update_time").last("LIMIT " + Math.max(1, limit))));
    }

    private List<QuestionDTO> toDtos(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> questionIds = questions.stream().map(Question::getId).collect(Collectors.toList());
        List<Long> categoryIds = questions.stream()
                .map(Question::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        List<Answer> answers = answerRepository.selectList(new QueryWrapper<Answer>().in("question_id", questionIds));
        Map<Long, Answer> answerMap = answers.stream().collect(Collectors.toMap(Answer::getQuestionId, answer -> answer, (first, second) -> first));

        Map<Long, Category> categoryMap = categoryIds.isEmpty()
                ? Collections.emptyMap()
                : categoryRepository.selectBatchIds(categoryIds).stream().collect(Collectors.toMap(Category::getId, category -> category));

        return questions.stream()
                .map(question -> toDto(question, answerMap.get(question.getId()), categoryMap.get(question.getCategoryId())))
                .collect(Collectors.toList());
    }

    private QuestionDTO toDto(Question question) {
        if (question == null) {
            return null;
        }
        Answer answer = answerRepository.selectOne(new QueryWrapper<Answer>().eq("question_id", question.getId()).last("LIMIT 1"));
        Category category = question.getCategoryId() == null ? null : categoryRepository.selectById(question.getCategoryId());
        return toDto(question, answer, category);
    }

    private QuestionDTO toDto(Question question, Answer answer, Category category) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setCategoryId(question.getCategoryId());
        dto.setTitle(question.getTitle());
        dto.setContent(question.getContent());
        dto.setDifficulty(question.getDifficulty());
        dto.setQuestionType(resolveQuestionType(question));
        dto.setViewCount(question.getViewCount());
        dto.setFavoriteCount(question.getFavoriteCount());
        dto.setCreateTime(question.getCreateTime());
        dto.setUpdateTime(question.getUpdateTime());
        dto.setCategory(category != null ? category : question.getCategory());
        dto.setCategoryName(category != null ? category.getName() : null);
        if (answer != null) {
            AnswerDTO answerDTO = new AnswerDTO();
            answerDTO.setId(answer.getId());
            answerDTO.setQuestionId(answer.getQuestionId());
            answerDTO.setContent(answer.getContent());
            answerDTO.setCreateTime(answer.getCreateTime());
            answerDTO.setUpdateTime(answer.getUpdateTime());
            dto.setAnswerDTO(answerDTO);
            dto.setAnswerContent(answer.getContent());
        }
        dto.setQuestionTypeText(questionTypeText(dto.getQuestionType()));
        return dto;
    }

    private void upsertAnswer(Long questionId, AnswerDTO answerDTO) {
        if (answerDTO == null || answerDTO.getContent() == null) {
            return;
        }
        Answer answer = answerRepository.selectOne(new QueryWrapper<Answer>().eq("question_id", questionId));
        if (answer == null) {
            answer = new Answer();
            answer.setQuestionId(questionId);
            answer.setContent(answerDTO.getContent());
            answerRepository.insert(answer);
        } else {
            answer.setContent(answerDTO.getContent());
            answerRepository.updateById(answer);
        }
    }

    private void applyKeywordFilter(QueryWrapper<Question> wrapper, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }
        String trimmedKeyword = keyword.trim();
        List<Answer> matchedAnswers = answerRepository.selectList(new QueryWrapper<Answer>().like("content", trimmedKeyword));
        List<Long> questionIds = matchedAnswers.stream()
                .map(Answer::getQuestionId)
                .distinct()
                .collect(Collectors.toList());
        wrapper.and(w -> {
            w.like("title", trimmedKeyword).or().like("content", trimmedKeyword);
            if (!questionIds.isEmpty()) {
                w.or().in("id", questionIds);
            }
        });
    }

    private void applyQuestionTypeFilter(QueryWrapper<Question> wrapper, String questionType) {
        String normalizedType = normalizeQuestionType(questionType);
        if (normalizedType == null || "all".equals(normalizedType)) {
            return;
        }
        if ("choice".equals(normalizedType)) {
            wrapper.in("question_type", "choice", "single", "multiple");
            return;
        }
        wrapper.eq("question_type", normalizedType);
    }

    private String resolveQuestionType(Question question) {
        String explicitType = normalizeQuestionType(question.getQuestionType());
        return explicitType != null ? explicitType : inferQuestionType(question);
    }

    private String normalizeQuestionType(String questionType) {
        if (questionType == null || questionType.trim().isEmpty()) {
            return null;
        }
        String value = questionType.trim().toLowerCase();
        if ("single".equals(value) || "radio".equals(value)) {
            return "single";
        }
        if ("multiple".equals(value) || "checkbox".equals(value)) {
            return "multiple";
        }
        if ("judge".equals(value) || "judgment".equals(value) || "true_false".equals(value) || "boolean".equals(value) || value.contains("判断")) {
            return "judge";
        }
        if ("blank".equals(value) || "fill".equals(value) || "fill_blank".equals(value) || value.contains("填空")) {
            return "blank";
        }
        if (value.contains("choice") || value.contains("select") || value.contains("选择")) {
            return "choice";
        }
        if (value.contains("essay") || value.contains("desc") || value.contains("subjective") || value.contains("描述") || value.contains("问答")) {
            return "essay";
        }
        return value;
    }

    private String inferQuestionType(Question question) {
        String text = ((question.getTitle() == null ? "" : question.getTitle()) + "\n" + (question.getContent() == null ? "" : question.getContent()));
        return text.matches("(?s).*(^|\\n|\\s)[A-D][\\.、\\)]\\s*\\S.*")
                || text.contains("选项")
                || text.contains("以下哪")
                || text.contains("下列哪")
                ? "choice"
                : "essay";
    }

    private String questionTypeText(String questionType) {
        if ("choice".equals(questionType) || "single".equals(questionType)) {
            return "单选题";
        }
        if ("multiple".equals(questionType)) {
            return "多选题";
        }
        if ("judge".equals(questionType)) {
            return "判断题";
        }
        if ("blank".equals(questionType)) {
            return "填空题";
        }
        return "描述题";
    }
}
