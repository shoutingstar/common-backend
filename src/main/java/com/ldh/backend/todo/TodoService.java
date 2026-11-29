package com.ldh.backend.todo;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.common.NotFoundException;
import com.ldh.backend.todo.dto.TodoRequest;
import com.ldh.backend.todo.dto.TodoResponse;

@Service
@Transactional(readOnly = true)
public class TodoService {

    private final TodoMapper todoMapper;

    public TodoService(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    public List<TodoResponse> findAll() {
        return todoMapper.findAll().stream()
                .map(TodoResponse::from)
                .toList();
    }

    public TodoResponse findById(Long id) {
        return TodoResponse.from(getOrThrow(id));
    }

    @Transactional
    public TodoResponse create(TodoRequest request) {
        Todo todo = new Todo(request.title(), Boolean.TRUE.equals(request.done()));
        todoMapper.insert(todo);
        // created_at 은 DB 기본값(now())이 채우므로 저장 후 다시 읽어 응답한다.
        return TodoResponse.from(getOrThrow(todo.getId()));
    }

    @Transactional
    public TodoResponse update(Long id, TodoRequest request) {
        Todo todo = getOrThrow(id);
        todo.setTitle(request.title());
        if (request.done() != null) {
            todo.setDone(request.done());
        }
        todoMapper.update(todo);
        return TodoResponse.from(todo);
    }

    @Transactional
    public void delete(Long id) {
        if (todoMapper.deleteById(id) == 0) {
            throw new NotFoundException("Todo not found: " + id);
        }
    }

    private Todo getOrThrow(Long id) {
        return todoMapper.findById(id)
                .orElseThrow(() -> new NotFoundException("Todo not found: " + id));
    }
}
