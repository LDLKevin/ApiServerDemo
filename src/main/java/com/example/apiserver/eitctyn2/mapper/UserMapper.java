package com.example.apiserver.eitctyn2.mapper;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;

import com.example.apiserver.eitctyn2.model.User;

@Mapper
public interface UserMapper {

    List<User> findAll();

    Optional<User> findById(long id);
}
