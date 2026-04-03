package com.myword.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "menus")
public class Menu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String path;

    @Column(nullable = false)
    private String icon;

    @Column(nullable = false)
    private Integer orderIndex;

    @Column(nullable = false)
    private boolean requireAdmin;

    @Column(name = "parent_id")
    private Long parentId;
}