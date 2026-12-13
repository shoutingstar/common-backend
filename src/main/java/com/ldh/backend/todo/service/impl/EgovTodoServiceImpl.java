package com.ldh.backend.todo.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.common.NotFoundException;
import com.ldh.backend.todo.dto.TodoRequest;
import com.ldh.backend.todo.dto.TodoResponse;
import com.ldh.backend.todo.service.EgovTodoService;
import com.ldh.backend.todo.service.TodoVO;

/**
 * 전자정부 표준프레임워크의 EgovAbstractServiceImpl 을 상속한다.
 * leaveaTrace(...) 로그, egovMessageSource 메시지 처리 등 공통 기능을 그대로 쓸 수 있다.
 */
@Service("todoService")
@Transactional(readOnly = true)
public class EgovTodoServiceImpl extends EgovAbstractServiceImpl implements EgovTodoService {

    private final TodoMapper todoMapper;

    public EgovTodoServiceImpl(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    @Override
    public List<TodoResponse> selectTodoList() {
        return todoMapper.selectList().stream()
                .map(TodoResponse::from)
                .toList();
    }

    @Override
    public TodoResponse selectTodo(Long id) {
        return TodoResponse.from(getOrThrow(id));
    }

    @Override
    @Transactional
    public TodoResponse insertTodo(TodoRequest request) {
        TodoVO todo = new TodoVO(request.title(), Boolean.TRUE.equals(request.done()));
        todoMapper.insert(todo);
        leaveaTrace("todo inserted: id=" + todo.getId());
        // created_at 은 DB 기본값(now())이 채우므로 저장 후 다시 읽어 응답한다.
        return TodoResponse.from(getOrThrow(todo.getId()));
    }

    @Override
    @Transactional
    public TodoResponse updateTodo(Long id, TodoRequest request) {
        TodoVO todo = getOrThrow(id);
        todo.setTitle(request.title());
        if (request.done() != null) {
            todo.setDone(request.done());
        }
        todoMapper.update(todo);
        return TodoResponse.from(todo);
    }

    @Override
    @Transactional
    public void deleteTodo(Long id) {
        if (todoMapper.deleteById(id) == 0) {
            throw new NotFoundException("Todo not found: " + id);
        }
    }

    private TodoVO getOrThrow(Long id) {
        return todoMapper.selectById(id)
                .orElseThrow(() -> new NotFoundException("Todo not found: " + id));
    }
}
