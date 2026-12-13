package com.ldh.backend.todo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.common.NotFoundException;
import com.ldh.backend.todo.dto.TodoRequest;
import com.ldh.backend.todo.dto.TodoResponse;

/** MyBatis 매퍼 SQL 과 eGov 서비스 구현이 실제로 도는지 확인한다(인메모리 H2). */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovTodoServiceTest {

    @Autowired
    private EgovTodoService todoService;

    @Test
    void crud() {
        TodoResponse created = todoService.insertTodo(new TodoRequest("첫 번째 할 일", null));
        assertThat(created.id()).isNotNull();
        assertThat(created.title()).isEqualTo("첫 번째 할 일");
        assertThat(created.done()).isFalse();
        assertThat(created.createdAt()).isNotNull();

        assertThat(todoService.selectTodoList()).extracting(TodoResponse::id).contains(created.id());

        TodoResponse updated = todoService.updateTodo(created.id(), new TodoRequest("수정된 할 일", true));
        assertThat(updated.title()).isEqualTo("수정된 할 일");
        assertThat(updated.done()).isTrue();

        todoService.deleteTodo(created.id());
        assertThatThrownBy(() -> todoService.selectTodo(created.id()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteMissingThrows() {
        assertThatThrownBy(() -> todoService.deleteTodo(999_999L))
                .isInstanceOf(NotFoundException.class);
    }
}
