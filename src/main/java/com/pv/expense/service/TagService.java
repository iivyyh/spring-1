package com.pv.expense.service;

import com.pv.expense.model.Tag;
import com.pv.expense.store.AppStore;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class TagService {
    private final AppStore store;
    public TagService(AppStore store) { this.store = store; }

    public List<Tag> all() { return store.getAllTags(); }
    public List<Tag> getOrCreateAll(Collection<String> names) {
        return store.getOrCreateAllTags(names);
    }
}
