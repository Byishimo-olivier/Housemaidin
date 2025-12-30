package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingRepository extends JpaRepository<Rating, Integer> {
}
