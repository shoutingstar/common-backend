package com.ldh.backend.todo.service;

import java.util.List;

import com.ldh.backend.todo.dto.TodoRequest;
import com.ldh.backend.todo.dto.TodoResponse;

/** 업무 서비스 인터페이스 (전자정부 표준프레임워크 관례: Egov*Service). */
public interface EgovTodoService {

    List<TodoResponse> selectTodoList();

    TodoResponse selectTodo(Long id);

    TodoResponse insertTodo(TodoRequest request);

    TodoResponse updateTodo(Long id, TodoRequest request);

    void deleteTodo(Long id);
}
