package com.ldh.backend.todo.service;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * todos 테이블에 대응하는 VO.
 * 전자정부 표준프레임워크 관례에 따라 service 패키지에 두고, MyBatis 가 setter 로 채운다.
 */
public class TodoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private boolean done;
    private OffsetDateTime createdAt;

    public TodoVO() {
    }

    public TodoVO(String title, boolean done) {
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
