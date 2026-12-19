package com.quadmlabs.saphikuna.video;

import com.quadmlabs.saphikuna.entity.WorkVideo;
import com.quadmlabs.saphikuna.repository.WorkVideoRepository;
import com.quadmlabs.saphikuna.service.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Videos de trabajos. Cada operación toca una sola fila, así que no necesita transacción propia. */
@Service
public class WorkVideoService {

    public record VideoRow(UUID id, String title, String url, boolean visible) {
    }

    private final WorkVideoRepository videos;
    private final StorageService storage;
    private final Clock clock;

    public WorkVideoService(WorkVideoRepository videos, StorageService storage, Clock clock) {
        this.videos = videos;
        this.storage = storage;
        this.clock = clock;
    }

    /** Todos, el más nuevo primero. */
    public List<VideoRow> list() {
        return videos.findAllByOrderByCreatedAtDesc().stream()
                .map(v -> new VideoRow(v.getVideoId(), v.getTitle(), storage.getPublicUrl(v.getVideoPath()),
                        v.isVisible()))
                .toList();
    }

    /** Sube el archivo y lo registra; si no se puede registrar, borra lo subido. */
    public void add(String title, MultipartFile file) {
        UUID id = UUID.randomUUID();
        String path = "videos/trabajos/" + id + ".mp4";
        storage.uploadVideo(file, path, StorageService.MAX_WORK_VIDEO_BYTES);

        WorkVideo video = new WorkVideo();
        video.setVideoId(id);
        video.setTitle(title.strip());
        video.setVideoPath(path);
        video.setCreatedAt(OffsetDateTime.now(clock));
        try {
            videos.save(video);
        } catch (RuntimeException e) {
            storage.delete(path);
            throw e;
        }
    }

    public void setVisible(UUID id, boolean visible) {
        WorkVideo video = videos.findById(id).orElseThrow();
        video.setVisible(visible);
        videos.save(video);
    }

    public void delete(UUID id) {
        WorkVideo video = videos.findById(id).orElseThrow();
        videos.delete(video);
        storage.delete(video.getVideoPath());
    }
}
