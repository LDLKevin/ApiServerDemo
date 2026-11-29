package com.example.apiserver.primary.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.example.apiserver.primary.model.Trip;

@Mapper
public interface TripMapper {

    List<Trip> findByCreatedBy(long userId);
}
