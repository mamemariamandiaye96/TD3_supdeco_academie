package sn.supdeco.academieapi.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SecurityAccessTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void requeteSansJetonRenvoie401() throws Exception {
        mockMvc.perform(get("/api/cours"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "MAT001", roles = {"ETUDIANT"})
    void etudiantSurListeEtudiantsRenvoie403() throws Exception {
        mockMvc.perform(get("/api/etudiants"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "prof.ndiaye", roles = {"ENSEIGNANT"})
    void enseignantCreationCoursRenvoie403() throws Exception {
        mockMvc.perform(post("/api/cours")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"GL500\",\"intitule\":\"Interdit\",\"credits\":3}"))
                .andExpect(status().isForbidden());
    }
}