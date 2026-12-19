package com.quadmlabs.saphikuna.video;

import com.quadmlabs.saphikuna.service.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/** Videos de trabajos: subir, ocultar y eliminar, todo en una sola pantalla. */
@Controller
@RequestMapping("/admin/videos")
public class WorkVideoController {

    private static final Logger log = LoggerFactory.getLogger(WorkVideoController.class);

    private static final String LIST = "redirect:/admin/videos";
    private static final int MAX_TITLE = 80;

    private final WorkVideoService service;
    private final StorageService storage;

    public WorkVideoController(WorkVideoService service, StorageService storage) {
        this.service = service;
        this.storage = storage;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("videos", service.list());
        model.addAttribute("activeMenu", "videos");
        return "admin/videos/list";
    }

    @PostMapping
    public String upload(@RequestParam(defaultValue = "") String title,
            @RequestParam(required = false) MultipartFile newVideo, RedirectAttributes redirect) {
        if (title.isBlank() || title.strip().length() > MAX_TITLE) {
            return fail(redirect, "videos.validation.title", title);
        }
        if (newVideo == null || newVideo.isEmpty()) {
            return fail(redirect, "videos.validation.file", title);
        }
        try {
            storage.validateVideo(newVideo, StorageService.MAX_WORK_VIDEO_BYTES);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("flashText", e.getMessage());
            redirect.addFlashAttribute("title", title);
            return LIST;
        }
        try {
            service.add(title, newVideo);
            redirect.addFlashAttribute("flashMessage", "videos.saved");
        } catch (RuntimeException e) {
            log.error("No se pudo subir el video", e);
            return fail(redirect, "videos.error", title);
        }
        return LIST;
    }

    @PostMapping("/{id}/visible")
    public String visibility(@PathVariable UUID id, @RequestParam boolean visible, RedirectAttributes redirect) {
        try {
            service.setVisible(id, visible);
            redirect.addFlashAttribute("flashMessage", visible ? "videos.shown" : "videos.unshown");
        } catch (RuntimeException e) {
            log.error("No se pudo cambiar el video {}", id, e);
            redirect.addFlashAttribute("flashError", "videos.error");
        }
        return LIST;
    }

    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable UUID id, RedirectAttributes redirect) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("flashMessage", "videos.deleted");
        } catch (RuntimeException e) {
            log.error("No se pudo eliminar el video {}", id, e);
            redirect.addFlashAttribute("flashError", "videos.error");
        }
        return LIST;
    }

    private static String fail(RedirectAttributes redirect, String messageKey, String title) {
        redirect.addFlashAttribute("flashError", messageKey);
        redirect.addFlashAttribute("title", title);
        return LIST;
    }
}
