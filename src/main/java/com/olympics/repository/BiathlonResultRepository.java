package com.olympics.repository;

import com.olympics.entity.BiathlonResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiathlonResultRepository extends JpaRepository<BiathlonResult, Long> {

    List<BiathlonResult> findByCompetitionId(Long competitionId);
    @Query("SELECT r FROM BiathlonResult r " +
           "JOIN r.competition c " +
           "WHERE r.competition.id = :competitionId " +
           "AND r.dnf = false " +
           "AND r.skiTime IS NOT NULL " +
           "ORDER BY (r.skiTime + (r.missedShots * c.penaltySeconds)) ASC")
    List<BiathlonResult> findFinalRankingByCompetitionId(@Param("competitionId") Long competitionId);

    boolean existsByAthleteIdAndCompetitionId(Long athleteId, Long competitionId);
}
