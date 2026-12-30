package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import static org.mockito.Mockito.when;



@SpringJUnitConfig(CategoryService.class)
class CategoryServiceTest {
    @MockitoBean
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryService categoryService;

    @Test
    void getAllCategories() {
        Category category1 = new Category();
        category1.setCategoryId(1);
        category1.setName("Electronics");
        category1.setDescription("Electronic Devices");

        Category category2 = new Category();
        category2.setCategoryId(2);
        category2.setName("Clothing");
        category2.setDescription("Cloths and Fashion");

        List<Category> categoryList = List.of(category1, category2);
        when(categoryRepository.findAll()).thenReturn(categoryList);
        List<Category> actualList = categoryService.getAllCategories();

        assertEquals(2, actualList.size());
        assertEquals(categoryList, actualList);
    }



}