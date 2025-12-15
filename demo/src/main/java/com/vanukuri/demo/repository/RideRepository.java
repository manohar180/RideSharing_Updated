package com.vanukuri.demo.repository;

import com.vanukuri.demo.model.Ride;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RideRepository extends MongoRepository<Ride, String> {
}