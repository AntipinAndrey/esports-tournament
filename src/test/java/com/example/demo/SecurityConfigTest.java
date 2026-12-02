package com.example.demo;

import com.example.demo.config.SecurityConfig;
import com.example.demo.controller.ApiExceptionHandler;
import com.example.demo.controller.TeamController;
import com.example.demo.dto.TeamResponse;
import com.example.demo.service.SecurityUserDetailsService;
import com.example.demo.service.TeamService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TeamController.class)
@AutoConfigureMockMvc
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeamService teamService;

    @MockitoBean
    private SecurityUserDetailsService securityUserDetailsService;

    @Test
    void playerCanReadTeams() throws Exception {
        when(teamService.findAll(null)).thenReturn(List.of(
                new TeamResponse("Falcons", "FLC", "USA", 88, 0)
        ));

        mockMvc.perform(get("/api/teams")
                        .with(user("player").roles("PLAYER")))
                .andExpect(status().isOk());
    }

    @Test
    void playerCannotCreateTeam() throws Exception {
        mockMvc.perform(post("/api/teams")
                        .with(user("player").roles("PLAYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamName": "Falcons",
                                  "tag": "FLC",
                                  "country": "USA",
                                  "rating": 88
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void organizerCanCreateTeam() throws Exception {
        when(teamService.create(any())).thenReturn(
                new TeamResponse("Falcons", "FLC", "USA", 88, 0)
        );

        mockMvc.perform(post("/api/teams")
                        .with(user("organizer").roles("ORGANIZER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamName": "Falcons",
                                  "tag": "FLC",
                                  "country": "USA",
                                  "rating": 88
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void organizerCannotDeleteTeam() throws Exception {
        mockMvc.perform(delete("/api/teams/Falcons")
                        .with(user("organizer").roles("ORGANIZER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanDeleteTeam() throws Exception {
        doNothing().when(teamService).delete("Falcons");

        mockMvc.perform(delete("/api/teams/Falcons")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }
}
