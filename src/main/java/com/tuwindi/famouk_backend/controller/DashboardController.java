package com.tuwindi.famouk_backend.controller;


import com.tuwindi.famouk_backend.service.BlogService;
import com.tuwindi.famouk_backend.service.CategorieService;
import com.tuwindi.famouk_backend.service.EventService;
import com.tuwindi.famouk_backend.service.HeadImageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final CategorieService categorieService;
    private final EventService eventService;
    private final HeadImageService headImageService;
    private final BlogService blogService;

    public DashboardController(
            CategorieService categorieService,
            EventService eventService,
            HeadImageService headImageService,
            BlogService blogService
    ) {
        this.categorieService = categorieService;
        this.eventService = eventService;
        this.headImageService = headImageService;
        this.blogService = blogService;
    }

    @GetMapping("/count/categories")
    public Map<String, Long> countCategories() {
        return Map.of("count", categorieService.countCategories());
    }

    @GetMapping("/count/events")
    public Map<String, Long> countEvents() {
        return Map.of("count", eventService.countEvents());
    }

    @GetMapping("/count/head-images")
    public Map<String, Long> countHeadImages() {
        return Map.of("count", headImageService.countHeadImages());
    }

    @GetMapping("/count/blogs")
    public Map<String, Long> countBlogs() {
        return Map.of("count", blogService.countBlogs());
    }

    @GetMapping("/count/all")
public Map<String, Long> countAll() {
    return Map.of(
        "categories", categorieService.countCategories(),
        "events", eventService.countEvents(),
        "headImages", headImageService.countHeadImages(),
        "blogs", blogService.countBlogs()
    );
}

}
