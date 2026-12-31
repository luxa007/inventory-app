package com.Luxa.inventory;

import com.Luxa.inventory.model.Role;
import com.Luxa.inventory.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** SEC-05: when switched on, new accounts are always Viewer. */
@SpringBootTest(properties = "app.registration.enabled=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RegistrationEnabledTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository users;

    @Test
    void newAccountIsViewerEvenIfRoleIsPosted() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                .param("username", "newperson").param("password", "secret123")
                .param("role", "ADMIN"))
                .andExpect(status().is3xxRedirection());
        assertThat(users.findByUsername("newperson").orElseThrow().getRole()).isEqualTo(Role.VIEWER);
    }
}
