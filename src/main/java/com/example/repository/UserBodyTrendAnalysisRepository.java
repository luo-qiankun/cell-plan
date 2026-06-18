package com.example.repository;

import com.example.entity.UserBodyTrendAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户身体趋势AI分析结果数据访问接口
 */
@Repository
public interface UserBodyTrendAnalysisRepository extends JpaRepository<UserBodyTrendAnalysis, Long> {

    /**
     * 根据用户ID查询所有分析结果
     */
    List<UserBodyTrendAnalysis> findByUserId(Long userId);

    /**
     * 根据用户ID查询最新一条分析结果
     */
    UserBodyTrendAnalysis findFirstByUserIdOrderByCreatedAtDesc(Long userId);
}
