package com.olympics.repository;

import com.olympics.entity.SkiSlalomResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkiSlalomResultRepository extends JpaRepository<SkiSlalomResult, Long> {

    List<SkiSlalomResult> findByCompetitionId(Long competitionId);

    @Query("SELECT r FROM SkiSlalomResult r " +
           "WHERE r.competition.id = :competitionId " +
           "AND r.dnfRun1 = false " +
           "ORDER BY r.run1Time ASC")
    List<SkiSlalomResult> findRun1RankingByCompetitionId(@Param("competitionId") Long competitionId);

    @Query("SELECT r FROM SkiSlalomResult r " +
           "WHERE r.competition.id = :competitionId " +
           "AND r.dnfRun1 = false " +
           "AND r.dnfRun2 = false " +
           "AND r.run2Time IS NOT NULL " +
           "ORDER BY (r.run1Time + r.run2Time) ASC")
    List<SkiSlalomResult> findFinalRankingByCompetitionId(@Param("competitionId") Long competitionId);

    boolean existsByAthleteIdAndCompetitionId(Long athleteId, Long competitionId);
}
