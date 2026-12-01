package com.campusfind.service;

import com.campusfind.dto.ItemDto;
import com.campusfind.entity.Item;
import com.campusfind.entity.ItemType;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "in", "on", "at", "by", "for", "with", "about", "against", "between",
            "into", "through", "during", "before", "after", "above", "below", "to", "from", "up",
            "down", "out", "off", "over", "under", "again", "further", "then", "once", "here",
            "there", "when", "where", "why", "how", "all", "any", "both", "each", "few", "more",
            "most", "other", "some", "such", "no", "nor", "not", "only", "own", "same", "so",
            "than", "too", "very", "s", "t", "can", "will", "just", "don", "should", "now", "my",
            "i", "me", "we", "our", "you", "your", "he", "she", "it", "they", "them", "is", "was",
            "are", "were", "be", "been", "being", "have", "has", "had", "do", "does", "did",
            "lost", "found", "item", "report", "please", "help"
    ));

    // Maximum component points
    private static final double MAX_TEXT_POINTS = 45.0;
    private static final double MAX_CATEGORY_POINTS = 25.0;
    private static final double MAX_LOCATION_POINTS = 20.0;
    private static final double MAX_DATE_POINTS = 10.0;

    // Minimum threshold for realistic candidates (insufficient evidence returns no candidates)
    private static final double MIN_MATCH_THRESHOLD = 35.0;

    public List<ItemDto.MatchResult> findMatches(Item sourceItem, List<Item> candidates, ItemService itemService) {
        ItemType targetType = (sourceItem.getType() == ItemType.LOST) ? ItemType.FOUND : ItemType.LOST;

        List<ItemDto.MatchResult> results = new ArrayList<>();

        Set<String> sourceTitleTokens = extractKeywords(sourceItem.getTitle());
        Set<String> sourceDescTokens = extractKeywords(sourceItem.getDescription());
        Set<String> sourceAllTokens = new HashSet<>(sourceTitleTokens);
        sourceAllTokens.addAll(sourceDescTokens);

        for (Item candidate : candidates) {
            // Must be opposing type and not same item
            if (candidate.getType() != targetType || Objects.equals(candidate.getId(), sourceItem.getId())) {
                continue;
            }

            double totalScore = 0.0;
            List<String> reasons = new ArrayList<>();

            // 1. Text Similarity (Title & Description, up to 45 pts)
            Set<String> candTitleTokens = extractKeywords(candidate.getTitle());
            Set<String> candDescTokens = extractKeywords(candidate.getDescription());
            Set<String> candAllTokens = new HashSet<>(candTitleTokens);
            candAllTokens.addAll(candDescTokens);

            // Title intersection
            Set<String> titleCommon = new HashSet<>(sourceTitleTokens);
            titleCommon.retainAll(candTitleTokens);

            // Overall distinct intersection across all content (avoids double counting)
            Set<String> allCommon = new HashSet<>(sourceAllTokens);
            allCommon.retainAll(candAllTokens);

            if (!allCommon.isEmpty()) {
                // Jaccard similarity across entire distinct token sets
                int unionSize = sourceAllTokens.size() + candAllTokens.size() - allCommon.size();
                double jaccard = unionSize > 0 ? (double) allCommon.size() / unionSize : 0.0;

                // Overlap ratio relative to the shorter item description
                int minSize = Math.min(sourceAllTokens.size(), candAllTokens.size());
                double overlapRatio = minSize > 0 ? (double) allCommon.size() / minSize : 0.0;

                // Title similarity component (up to 25 pts)
                double titlePoints = 0.0;
                if (!titleCommon.isEmpty()) {
                    int titleUnion = sourceTitleTokens.size() + candTitleTokens.size() - titleCommon.size();
                    double titleJaccard = titleUnion > 0 ? (double) titleCommon.size() / titleUnion : 0.0;
                    double titleOverlap = Math.min(sourceTitleTokens.size(), candTitleTokens.size()) > 0
                            ? (double) titleCommon.size() / Math.min(sourceTitleTokens.size(), candTitleTokens.size())
                            : 0.0;
                    titlePoints = (0.5 * titleJaccard + 0.5 * titleOverlap) * 25.0;
                }

                // Description/Overall content component (up to 20 pts)
                double contentPoints = (0.5 * jaccard + 0.5 * overlapRatio) * 20.0;

                double textPoints = Math.min(MAX_TEXT_POINTS, titlePoints + contentPoints);

                if (textPoints >= 1.0) {
                    totalScore += textPoints;
                    reasons.add(String.format("Keyword overlap [%s] (+%.1f pts)",
                            String.join(", ", allCommon), textPoints));
                }
            }

            // 2. Category Match (up to 25 pts)
            boolean exactCategory = sourceItem.getCategory() != null &&
                    sourceItem.getCategory().equalsIgnoreCase(candidate.getCategory());
            if (exactCategory) {
                totalScore += MAX_CATEGORY_POINTS;
                reasons.add(String.format("Exact category match: '%s' (+%.0f pts)",
                        sourceItem.getCategory(), MAX_CATEGORY_POINTS));
            }

            // Guard: If both Category does NOT match AND there are NO shared keywords, items are unrelated
            if (!exactCategory && allCommon.isEmpty()) {
                continue;
            }

            // 3. Location Proximity / Similarity (up to 20 pts)
            if (sourceItem.getLocation() != null && candidate.getLocation() != null) {
                String loc1 = sourceItem.getLocation().toLowerCase().trim();
                String loc2 = candidate.getLocation().toLowerCase().trim();

                if (!loc1.isEmpty() && !loc2.isEmpty()) {
                    if (loc1.equalsIgnoreCase(loc2)) {
                        totalScore += MAX_LOCATION_POINTS;
                        reasons.add(String.format("Exact location match: '%s' (+%.0f pts)",
                                sourceItem.getLocation(), MAX_LOCATION_POINTS));
                    } else if (loc1.contains(loc2) || loc2.contains(loc1)) {
                        double partialLoc = 14.0;
                        totalScore += partialLoc;
                        reasons.add(String.format("Contained location match (+%.0f pts)", partialLoc));
                    } else {
                        // Word-level location intersection
                        Set<String> locTok1 = extractKeywords(loc1);
                        Set<String> locTok2 = extractKeywords(loc2);
                        Set<String> commonLoc = new HashSet<>(locTok1);
                        commonLoc.retainAll(locTok2);

                        if (!commonLoc.isEmpty()) {
                            int locUnion = locTok1.size() + locTok2.size() - commonLoc.size();
                            double locJaccard = locUnion > 0 ? (double) commonLoc.size() / locUnion : 0.0;
                            double locPoints = Math.min(10.0, Math.max(3.0, locJaccard * 10.0));
                            totalScore += locPoints;
                            reasons.add(String.format("Matching location cues [%s] (+%.1f pts)",
                                    String.join(", ", commonLoc), locPoints));
                        }
                    }
                }
            }

            // 4. Incident Date Proximity (up to 10 pts)
            if (sourceItem.getIncidentDate() != null && candidate.getIncidentDate() != null) {
                long daysDiff = Math.abs(ChronoUnit.DAYS.between(sourceItem.getIncidentDate(), candidate.getIncidentDate()));
                if (daysDiff == 0) {
                    totalScore += MAX_DATE_POINTS;
                    reasons.add(String.format("Same incident date (+%.0f pts)", MAX_DATE_POINTS));
                } else if (daysDiff <= 2) {
                    double datePts = 7.0;
                    totalScore += datePts;
                    reasons.add(String.format("Incident dates within %d days (+%.0f pts)", daysDiff, datePts));
                } else if (daysDiff <= 7) {
                    double datePts = 4.0;
                    totalScore += datePts;
                    reasons.add(String.format("Incident dates within %d days (+%.0f pts)", daysDiff, datePts));
                } else if (daysDiff <= 14) {
                    double datePts = 2.0;
                    totalScore += datePts;
                    reasons.add(String.format("Incident dates within %d days (+%.0f pts)", daysDiff, datePts));
                }
            }

            // Strictly normalize score between 0.0 and 100.0 without artificial floor
            double normalizedScore = Math.min(100.0, Math.max(0.0, Math.round(totalScore * 10.0) / 10.0));

            // Return candidates only when evidence is sufficient (>= 35.0%)
            // and there is at least some direct text or category correlation
            if (normalizedScore >= MIN_MATCH_THRESHOLD && (!allCommon.isEmpty() || exactCategory)) {
                results.add(ItemDto.MatchResult.builder()
                        .item(itemService.mapToDto(candidate))
                        .matchScore(normalizedScore)
                        .matchReason(String.join("; ", reasons))
                        .build());
            }
        }

        // Sort descending by match score
        results.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));

        return results;
    }

    private Set<String> extractKeywords(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptySet();
        }
        String[] words = text.toLowerCase().replaceAll("[^a-zA-Z0-9\\s]", " ").split("\\s+");
        return Arrays.stream(words)
                .filter(w -> w.length() > 2 && !STOP_WORDS.contains(w))
                .collect(Collectors.toSet());
    }
}
