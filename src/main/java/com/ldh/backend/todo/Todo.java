package com.ldh.backend.todo;

import java.time.OffsetDateTime;

/** todos 테이블에 대응하는 도메인 객체. MyBatis 가 setter 로 채운다. */
public class Todo {

    private Long id;
    private String title;
    private boolean done;
    private OffsetDateTime createdAt;

    public Todo() {
    }

    public Todo(String title, boolean done) {
        this.title = title;
        this.done = done;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
