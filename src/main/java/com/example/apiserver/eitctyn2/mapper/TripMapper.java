package com.example.apiserver.eitctyn2.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.example.apiserver.eitctyn2.model.Trip;

@Mapper
public interface TripMapper {

    List<Trip> findByCreatedBy(long userId);
}
