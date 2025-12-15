package com.vanukuri.demo.service;

import com.vanukuri.demo.model.Ride;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final MongoTemplate mongoTemplate;

    public AnalyticsService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<Map> getRidesPerDay() {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.project("createdDate")
                        .andExpression("dateToString('%Y-%m-%d', createdDate)").as("date"),
                Aggregation.group("date").count().as("count"),
                Aggregation.sort(Sort.Direction.ASC, "_id")
        );
        return mongoTemplate.aggregate(agg, "rides", Map.class).getMappedResults();
    }

    public Map<String, Object> getDriverSummary(String driverId) {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("driverId").is(driverId)),
                Aggregation.group()
                        .count().as("totalRides")
                        .sum("fare").as("totalEarnings")
                        .avg("distanceKm").as("avgDistance")
        );
        return mongoTemplate.aggregate(agg, "rides", Map.class).getUniqueMappedResult();
    }

    public Map<String, Object> getUserSpending(String userId) {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("userId").is(userId).and("status").is("COMPLETED")),
                Aggregation.group()
                        .sum("fare").as("totalSpent")
                        .count().as("totalRides")
        );
        return mongoTemplate.aggregate(agg, "rides", Map.class).getUniqueMappedResult();
    }

    public List<Map> getStatusSummary() {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.group("status").count().as("count")
        );
        return mongoTemplate.aggregate(agg, "rides", Map.class).getMappedResults();
    }
}