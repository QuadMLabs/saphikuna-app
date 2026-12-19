package com.quadmlabs.saphikuna.video;

import com.quadmlabs.saphikuna.controller.PermissiveSecurity;
import com.quadmlabs.saphikuna.service.StorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pantalla de videos de trabajos. */
@WebMvcTest(WorkVideoController.class)
@Import(PermissiveSecurity.class)
class WorkVideoViewsTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    WorkVideoService service;
    @MockitoBean
    StorageService storage;

    private final MockMultipartFile file =
            new MockMultipartFile("newVideo", "marca.mp4", "video/mp4", new byte[] { 1, 2, 3 });

    @Test
    void theListShowsEachVideoAndWhetherItIsHidden() throws Exception {
        when(service.list()).thenReturn(List.of(
                new WorkVideoService.VideoRow(UUID.randomUUID(), "Marca Andina", "http://s/a.mp4", false)));

        mvc.perform(get("/admin/videos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Marca Andina")))
                .andExpect(content().string(containsString("http://s/a.mp4#t=3")))
                .andExpect(content().string(containsString("Oculto")))
                .andExpect(content().string(containsString("Mostrar en la tienda")));
    }

    @Test
    void anEmptyListRenders() throws Exception {
        mvc.perform(get("/admin/videos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Todavía no hay videos.")));
    }

    @Test
    void uploadingSavesTheVideo() throws Exception {
        mvc.perform(multipart("/admin/videos").file(file).param("title", "Marca Andina"))
                .andExpect(redirectedUrl("/admin/videos"))
                .andExpect(flash().attribute("flashMessage", "videos.saved"));

        verify(service).add(eq("Marca Andina"), any());
    }

    @Test
    void aVideoWithoutTitleIsNotUploaded() throws Exception {
        mvc.perform(multipart("/admin/videos").file(file).param("title", " "))
                .andExpect(flash().attribute("flashError", "videos.validation.title"));

        verify(service, never()).add(any(), any());
    }

    @Test
    void hidingAVideo() throws Exception {
        UUID id = UUID.randomUUID();

        mvc.perform(post("/admin/videos/{id}/visible", id).param("visible", "false"))
                .andExpect(flash().attribute("flashMessage", "videos.unshown"));

        verify(service).setVisible(id, false);
    }
}
