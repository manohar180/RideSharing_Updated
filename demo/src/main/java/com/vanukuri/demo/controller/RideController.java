package com.vanukuri.demo.controller;

import com.vanukuri.demo.model.Ride;
import com.vanukuri.demo.service.RideService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping("/rides")
    public Ride createRide(@RequestBody Ride ride) {
        return rideService.createRide(ride);
    }

    @PostMapping("/driver/rides/{id}/accept")
    public Ride acceptRide(@PathVariable String id) {
        return rideService.acceptRide(id);
    }

    @PostMapping("/rides/{id}/complete")
    public Ride completeRide(@PathVariable String id) {
        return rideService.completeRide(id);
    }

    @GetMapping("/rides/search")
    public List<Ride> searchRides(@RequestParam String text) {
        return rideService.searchRides(text);
    }

    @GetMapping("/rides/filter-distance")
    public List<Ride> filterByDistance(@RequestParam Double min, @RequestParam Double max) {
        return rideService.filterByDistance(min, max);
    }

    @GetMapping("/rides/filter-date-range")
    public List<Ride> filterByDateRange(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return rideService.filterByDateRange(start, end);
    }

    @GetMapping("/rides/sort")
    public List<Ride> sortByFare(@RequestParam String order) {
        return rideService.sortByFare(order);
    }

    @GetMapping("/rides/user/{userId}")
    public List<Ride> getRidesByUser(@PathVariable String userId) {
        return rideService.getRidesByUser(userId);
    }

    @GetMapping("/rides/user/{userId}/status/{status}")
    public List<Ride> getRidesByUserAndStatus(@PathVariable String userId, @PathVariable String status) {
        return rideService.getRidesByUserAndStatus(userId, status);
    }

    @GetMapping("/driver/{driverId}/active-rides")
    public List<Ride> getActiveRidesForDriver(@PathVariable String driverId) {
        return rideService.getActiveRidesForDriver(driverId);
    }

    @GetMapping("/rides/filter-status")
    public List<Ride> filterByStatusAndKeyword(@RequestParam String status, @RequestParam String search) {
        return rideService.filterByStatusAndKeyword(status, search);
    }

    @GetMapping("/rides/advanced-search")
    public List<Ride> advancedSearch(@RequestParam(required = false) String search,
                                     @RequestParam(required = false) String status,
                                     @RequestParam(defaultValue = "fare") String sort,
                                     @RequestParam(defaultValue = "asc") String order,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return rideService.advancedSearch(search, status, sort, order, page, size);
    }

    @GetMapping("/rides/date/{date}")
    public List<Ride> getRidesByDate(@PathVariable LocalDate date) {
        return rideService.getRidesByDate(date);
    }
}