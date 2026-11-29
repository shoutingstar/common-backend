package com.ldh.backend.todo;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SQL 은 resources/mapper/TodoMapper.xml 에 있다.
 * 간단한 쿼리는 @Select 같은 애노테이션으로 써도 되지만, 이 프로젝트는 XML 로 통일한다.
 */
@Mapper
public interface TodoMapper {

    List<Todo> findAll();

    Optional<Todo> findById(@Param("id") Long id);

    void insert(Todo todo);

    int update(Todo todo);

    int deleteById(@Param("id") Long id);
}
