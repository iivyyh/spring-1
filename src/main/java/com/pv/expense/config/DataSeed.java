package com.pv.expense.config;

import com.pv.expense.service.CategoryService;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class DataSeed {

  private final CategoryService categories;

  public DataSeed(CategoryService categories) {
    this.categories = categories;
  }

  @PostConstruct
  public void init() {
    // Seed just once if empty
    // if (categories.isEmpty()) {
    //   categories.create("Plata");          // income
    //   categories.create("Honorari");       // income
    //   categories.create("Hrana");          // expense
    //   categories.create("Prevoz");         // expense
    //   categories.create("Stan/Komunalije");// expense
    // }
  }
}
