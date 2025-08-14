package com.pv.expense.service;

import com.pv.expense.model.Category;
import com.pv.expense.store.AppStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    private final AppStore store;

    public CategoryService(AppStore store) {
        this.store = store;
    }

    public List<Category> all() {
        return store.getAllCategories();
    }
}
