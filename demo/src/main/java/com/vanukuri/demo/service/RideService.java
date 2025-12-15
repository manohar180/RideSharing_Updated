package com.vanukuri.demo.service;

import com.vanukuri.demo.model.Ride;
import com.vanukuri.demo.model.User;
import com.vanukuri.demo.repository.RideRepository;
import com.vanukuri.demo.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public RideService(RideRepository rideRepository, UserRepository userRepository, MongoTemplate mongoTemplate) {
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow();
    }

    public Ride createRide(Ride ride) {
        User user = getCurrentUser();
        ride.setUserId(user.getId());
        ride.setStatus("REQUESTED");
        ride.setCreatedDate(new Date());
        return rideRepository.save(ride);
    }

    public Ride acceptRide(String rideId) {
        User driver = getCurrentUser();
        Ride ride = rideRepository.findById(rideId).orElseThrow();
        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");
        return rideRepository.save(ride);
    }

    public Ride completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId).orElseThrow();
        ride.setStatus("COMPLETED");
        return rideRepository.save(ride);
    }

    public List<Ride> searchRides(String text) {
        Query query = new Query();
        query.addCriteria(new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(text, "i"),
                Criteria.where("dropLocation").regex(text, "i")
        ));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> filterByDistance(Double min, Double max) {
        Query query = new Query();
        query.addCriteria(Criteria.where("distanceKm").gte(min).lte(max));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> filterByDateRange(LocalDate start, LocalDate end) {
        Date startDate = Date.from(start.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(end.atStartOfDay(ZoneId.systemDefault()).plusDays(1).toInstant());

        Query query = new Query();
        query.addCriteria(Criteria.where("createdDate").gte(startDate).lt(endDate));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> sortByFare(String order) {
        Query query = new Query();
        query.with(Sort.by(order.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, "fare"));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> getRidesByUser(String userId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> getRidesByUserAndStatus(String userId, String status) {
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId).and("status").is(status));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> getActiveRidesForDriver(String driverId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("driverId").is(driverId).and("status").is("ACCEPTED"));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> filterByStatusAndKeyword(String status, String text) {
        Query query = new Query();
        Criteria statusCriteria = Criteria.where("status").is(status);
        Criteria keywordCriteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(text, "i"),
                Criteria.where("dropLocation").regex(text, "i")
        );
        query.addCriteria(new Criteria().andOperator(statusCriteria, keywordCriteria));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> advancedSearch(String text, String status, String sortField, String order, int page, int size) {
        Query query = new Query();
        if (text != null && !text.isEmpty()) {
            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("pickupLocation").regex(text, "i"),
                    Criteria.where("dropLocation").regex(text, "i")
            ));
        }
        if (status != null && !status.isEmpty()) {
            query.addCriteria(Criteria.where("status").is(status));
        }
        query.with(Sort.by(order.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortField));
        query.with(PageRequest.of(page, size));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> getRidesByDate(LocalDate date) {
        Date start = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        Query query = new Query();
        query.addCriteria(Criteria.where("createdDate").gte(start).lt(end));
        return mongoTemplate.find(query, Ride.class);
    }
}