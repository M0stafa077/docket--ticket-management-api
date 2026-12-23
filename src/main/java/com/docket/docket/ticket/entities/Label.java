package com.docket.docket.ticket.entities;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.docket.docket.common.entities.BaseEntity;
import com.docket.docket.project.entities.Project;
import com.docket.docket.ticket.dtos.LabelDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "labels")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Label extends BaseEntity {

    public static final int NAME_MAX_LENGTH = 50;
    public static final int MAX_PER_PROJECT = 200;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Project project;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    public static Label of(Project project, String name) {
        Label label = new Label();
        label.project = project;
        label.name = name;
        return label;
    }

    public boolean isSystem() {
        return project == null;
    }

    public void rename(String newName) {
        name = newName;
    }

    public LabelDto toDto() {
        return new LabelDto(getId(), name, isSystem());
    }
}
