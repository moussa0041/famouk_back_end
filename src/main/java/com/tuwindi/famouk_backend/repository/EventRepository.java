package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.Categorie;
import com.tuwindi.famouk_backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, String>{
        List<Event> findByCategorie(Categorie categorie);
        List<Event> findByActive(boolean isAcyive);

}
