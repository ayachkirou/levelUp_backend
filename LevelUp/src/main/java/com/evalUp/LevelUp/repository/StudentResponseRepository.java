package com.evalUp.LevelUp.repository;

import com.evalUp.LevelUp.entity.StudentResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentResponseRepository extends JpaRepository<StudentResponse, String> {

    List<StudentResponse> findBySessionIdOrderBySubmittedAtDesc(String sessionId);

    int countBySessionId(String sessionId);
}
