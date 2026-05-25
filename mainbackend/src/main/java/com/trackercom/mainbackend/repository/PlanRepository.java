package com.trackercom.mainbackend.repository;

import com.trackercom.mainbackend.model.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanRepository extends JpaRepository<Plan, String> {

    List<Plan> findByActiveTrue();
}
