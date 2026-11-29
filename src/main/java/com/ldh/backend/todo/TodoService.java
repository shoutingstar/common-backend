package com.ldh.backend.todo;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.todo.dto.TodoRequest;
import com.ldh.backend.todo.dto.TodoResponse;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<TodoResponse> findAll() {
        return todoRepository.findAllByOrderByIdDesc().stream()
                .map(TodoResponse::from)
                .toList();
    }

    @Transactional
    public TodoResponse create(TodoRequest request) {
        Todo todo = new Todo(request.title());
        if (request.done() != null) {
            todo.setDone(request.done());
        }
        return TodoResponse.from(todoRepository.save(todo));
    }

    @Transactional
    public TodoResponse update(Long id, TodoRequest request) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Todo not found: " + id));
        todo.setTitle(request.title());
        if (request.done() != null) {
            todo.setDone(request.done());
        }
        return TodoResponse.from(todo);
    }

    @Transactional
    public void delete(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new EntityNotFoundException("Todo not found: " + id);
        }
        todoRepository.deleteById(id);
    }
}
