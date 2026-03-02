package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.HeadImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HeadImageRepository extends JpaRepository<HeadImage, String>{
    // List<HeadImage> findByOwner(User owner);
    HeadImage findHeadImageByPageName(String pageName);
    Optional<HeadImage> findByPageName(String pageName);


}
