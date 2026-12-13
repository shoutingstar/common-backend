package com.ldh.backend.todo.service.impl;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.todo.service.TodoVO;

/** SQL 은 resources/mapper/TodoMapper.xml 에 있다. */
@Mapper
public interface TodoMapper {

    List<TodoVO> selectList();

    Optional<TodoVO> selectById(@Param("id") Long id);

    void insert(TodoVO todo);

    int update(TodoVO todo);

    int deleteById(@Param("id") Long id);
}
