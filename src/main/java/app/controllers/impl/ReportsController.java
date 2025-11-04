package app.controllers.impl;

import app.config.HibernateConfig;
import app.daos.impl.CandidateDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.services.SkillStatsService;
import io.javalin.http.Context;

import jakarta.persistence.EntityManagerFactory;
import java.util.*;

public class ReportsController {
    private final CandidateDAO dao;
    private final SkillStatsService stats = new SkillStatsService();

    public ReportsController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = CandidateDAO.getInstance(emf);
    }

    // US-6 see the candidate with the highest average popularity score
    // Endpoint: GET /reports/candidates/top-by-popularity
    public void topByPopularity(Context ctx) {
        SkillStatsService stats = new SkillStatsService();

        var all = dao.readAllWithSkills();
        if (all.isEmpty()) {
            ctx.status(404).json(Map.of("error", "No candidates found"));
            return;
        }

        Integer bestId = null;
        String bestName = null;
        double bestAverage = Double.NEGATIVE_INFINITY;

        for (CandidateDTO c : all) {
            // We start by enriching each candidate with stats from the external API
            c = stats.attachSkillStats(c);

            var popularityStream = c.getSkills().stream()
                    .map(SkillDTO::getPopularityScore)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue);

            var optionalAverage = popularityStream.average();
            if (optionalAverage.isPresent()) {
                double average = optionalAverage.getAsDouble();
                if (average > bestAverage) {
                    bestAverage = average;
                    bestId = c.getId();
                    bestName = c.getName();
                }
            }
        }

        if (bestId == null) {
            // If we can't find any candidates with popularity data
            ctx.status(404).json(Map.of("error", "No popularity data available"));
            return;
        }

        // Round to 2 decimals, not necessary but i feel like it makes it easy on the eyes
        double rounded = Math.round(bestAverage * 100.0) / 100.0;

        ctx.status(200).json(Map.of(
                "candidateId", bestId,
                "candidateName", bestName,
                "averagePopularity", rounded
        ));
    }
}