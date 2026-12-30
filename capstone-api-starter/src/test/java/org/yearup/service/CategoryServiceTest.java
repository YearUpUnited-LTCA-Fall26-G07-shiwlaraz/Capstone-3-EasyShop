package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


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
    @Test
    void getById() {
        Category category = new Category();
        category.setCategoryId(1);
        category.setName("Electronics");
        category.setDescription("Electronic Devices");

        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        Optional<Category> actual = categoryService.getById(1);
        assertEquals(Optional.of(category), actual);

    }
    @Test
    void getById_notFound() {
        Category category = new Category();
        category.setCategoryId(999);
        category.setName("Electronics");
        category.setDescription("Electronic Devices");

        when(categoryRepository.findById(999)).thenReturn(Optional.empty());
        Optional<Category> actual = categoryService.getById(999);
        assertEquals(Optional.empty(), actual);
    }
    @Test
    void createCategory() {
        Category category = new Category();
        category.setCategoryId(1);
        category.setName("Electronics");
        category.setDescription("Electronic Devices");

        when(categoryRepository.save(category)).thenReturn(category);
        Category actual = categoryService.create(category);
        assertEquals(category, actual);
    }

    @Test
    void updateExistingCategory() {
        Category category = new Category();
        category.setCategoryId(1);
        category.setName("Electronics");
        category.setDescription("Electronic Devices");

        Category category2 = new Category();

        category2.setName("Clothing");
        category2.setDescription("Cloths and Fashion");

        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(categoryRepository.save(category)).thenReturn(category);
        Category actual = categoryService.update(1, category2);
        assertEquals("Clothing", actual.getName());
        assertEquals("Cloths and Fashion", actual.getDescription());
        assertEquals(1, actual.getCategoryId());

        verify(categoryRepository).findById(1);
        verify(categoryRepository).save(category);

    }
    @Test
    void deleteCategory() {
        int categoryId = 1;

        when(categoryRepository.existsById(categoryId)).thenReturn(true);
        categoryService.delete(categoryId);
        verify(categoryRepository).deleteById(categoryId);
    }

    @Test
    void deleteCategory_notFound() {
        int categoryId = 999;
        when(categoryRepository.existsById(categoryId)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> categoryService.delete(categoryId));
        verify(categoryRepository, never()).deleteById(categoryId);
    }




}