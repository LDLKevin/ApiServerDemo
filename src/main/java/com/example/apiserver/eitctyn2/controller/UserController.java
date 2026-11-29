package com.example.apiserver.eitctyn2.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.apiserver.common.NotFoundException;
import com.example.apiserver.eitctyn2.mapper.TripMapper;
import com.example.apiserver.eitctyn2.mapper.UserMapper;
import com.example.apiserver.eitctyn2.model.Trip;
import com.example.apiserver.eitctyn2.model.User;

/** travel_planner 的唯讀 API。 */
@RestController
@RequestMapping("/api/travel/users")
public class UserController {

    private final UserMapper userMapper;
    private final TripMapper tripMapper;

    public UserController(UserMapper userMapper, TripMapper tripMapper) {
        this.userMapper = userMapper;
        this.tripMapper = tripMapper;
    }

    @GetMapping
    public List<User> list() {
        return userMapper.findAll();
    }

    @GetMapping("/{id}")
    public User get(@PathVariable long id) {
        return userMapper.findById(id).orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }

    @GetMapping("/{id}/trips")
    public List<Trip> trips(@PathVariable long id) {
        return tripMapper.findByCreatedBy(id);
    }
}
