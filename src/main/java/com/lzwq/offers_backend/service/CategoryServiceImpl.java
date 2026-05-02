package com.lzwq.offers_backend.service;

import com.lzwq.offers_backend.entity.Category;
import com.lzwq.offers_backend.entity.Question;
import com.lzwq.offers_backend.repository.CategoryRepository;
import com.lzwq.offers_backend.repository.QuestionRepository;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private QuestionRepository questionRepository;
    
    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.selectList(null);
    }
    
    @Override
    public Optional<Category> getCategoryById(Long id) {
        Category category = categoryRepository.selectById(id);
        return Optional.ofNullable(category);
    }
    
    @Override
    public Category createCategory(Category category) {
        categoryRepository.insert(category);
        return category;
    }
    
    @Override
    public Category updateCategory(Long id, Category category) {
        Category existingCategory = categoryRepository.selectById(id);
        if (existingCategory != null) {
            existingCategory.setName(category.getName());
            existingCategory.setDescription(category.getDescription());
            categoryRepository.updateById(existingCategory);
            return existingCategory;
        }
        return null;
    }
    
    @Override
    @Transactional
    public void deleteCategory(Long id) {
        questionRepository.update(null, new UpdateWrapper<Question>().eq("category_id", id).set("category_id", null));
        categoryRepository.deleteById(id);
    }

    @Override
    public long getCategoryCount() {
        return categoryRepository.selectCount(null);
    }
}
