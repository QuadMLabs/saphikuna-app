package com.quadmlabs.saphikuna.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Un video de un trabajo hecho para una marca; los visibles se muestran en el inicio de la tienda. */
@Getter
@Setter
@Entity
@Table(name = "workVideos")
public class WorkVideo {

    @Id
    @Column(name = "videoId")
    private UUID videoId;

    @Column(name = "title")
    private String title;

    @Column(name = "videoPath")
    private String videoPath;

    @Column(name = "visible")
    private boolean visible = true;

    @Column(name = "createdAt")
    private OffsetDateTime createdAt;
}
