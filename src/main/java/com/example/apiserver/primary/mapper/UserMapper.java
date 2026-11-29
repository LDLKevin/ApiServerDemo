package com.example.apiserver.primary.mapper;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;

import com.example.apiserver.primary.model.User;

@Mapper
public interface UserMapper {

    List<User> findAll();

    Optional<User> findById(long id);
}
