package com.homeease.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homeease.entity.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback , Integer >{

}
