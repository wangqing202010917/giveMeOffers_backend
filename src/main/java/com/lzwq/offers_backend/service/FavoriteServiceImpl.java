package com.lzwq.offers_backend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lzwq.offers_backend.entity.Category;
import com.lzwq.offers_backend.entity.Favorite;
import com.lzwq.offers_backend.entity.Question;
import com.lzwq.offers_backend.repository.CategoryRepository;
import com.lzwq.offers_backend.repository.FavoriteRepository;
import com.lzwq.offers_backend.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    @Transactional
    public boolean addFavorite(Long userId, Long questionId) {
        if (questionRepository.selectById(questionId) == null) {
            return false;
        }

        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("question_id", questionId);
        Favorite existingFavorite = favoriteRepository.selectOne(wrapper);
        if (existingFavorite != null) {
            return false;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setQuestionId(questionId);
        favorite.setCreateTime(new Date());
        favoriteRepository.insert(favorite);

        UpdateWrapper<Question> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", questionId).setSql("favorite_count = IFNULL(favorite_count, 0) + 1");
        questionRepository.update(null, updateWrapper);
        return true;
    }

    @Override
    @Transactional
    public boolean removeFavorite(Long userId, Long questionId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("question_id", questionId);
        Favorite existingFavorite = favoriteRepository.selectOne(wrapper);
        if (existingFavorite == null) {
            return false;
        }

        favoriteRepository.deleteById(existingFavorite.getId());

        UpdateWrapper<Question> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", questionId).setSql("favorite_count = GREATEST(IFNULL(favorite_count, 0) - 1, 0)");
        questionRepository.update(null, updateWrapper);
        return true;
    }

    @Override
    public boolean isFavorite(Long userId, Long questionId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("question_id", questionId);
        Favorite favorite = favoriteRepository.selectOne(wrapper);
        return favorite != null;
    }

    @Override
    public List<Favorite> getFavoritesByUserId(Long userId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).orderByDesc("create_time");
        List<Favorite> favorites = favoriteRepository.selectList(wrapper);
        if (favorites.isEmpty()) {
            return favorites;
        }

        List<Long> questionIds = favorites.stream().map(Favorite::getQuestionId).collect(Collectors.toList());
        Map<Long, Question> questionMap = questionRepository.selectBatchIds(questionIds)
                .stream()
                .collect(Collectors.toMap(Question::getId, question -> question));
        List<Long> categoryIds = questionMap.values().stream()
                .map(Question::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Category> categoryMap = categoryIds.isEmpty()
                ? Collections.emptyMap()
                : categoryRepository.selectBatchIds(categoryIds).stream().collect(Collectors.toMap(Category::getId, category -> category));

        for (Favorite favorite : favorites) {
            Question question = questionMap.get(favorite.getQuestionId());
            if (question == null) {
                continue;
            }
            Category category = categoryMap.get(question.getCategoryId());
            question.setCategory(category);
            favorite.setQuestion(question);
            favorite.setTitle(question.getTitle());
            favorite.setContent(question.getContent());
            favorite.setDifficulty(question.getDifficulty());
            favorite.setDifficultyText(getDifficultyText(question.getDifficulty()));
            favorite.setCategoryName(category == null ? null : category.getName());
        }
        return favorites;
    }

    private String getDifficultyText(Integer difficulty) {
        if (difficulty == null) {
            return "未标注";
        }
        switch (difficulty) {
            case 1:
                return "简单";
            case 2:
                return "中等";
            case 3:
                return "困难";
            default:
                return "未标注";
        }
    }
}
