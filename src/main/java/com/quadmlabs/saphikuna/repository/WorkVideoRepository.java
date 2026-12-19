package com.quadmlabs.saphikuna.repository;

import com.quadmlabs.saphikuna.entity.WorkVideo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkVideoRepository extends JpaRepository<WorkVideo, UUID> {

    List<WorkVideo> findAllByOrderByCreatedAtDesc();
}
