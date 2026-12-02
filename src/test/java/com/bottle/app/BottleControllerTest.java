package com.bottle.app;

import com.bottle.app.application.BottleService;
import com.bottle.app.domain.BottleRepository;
import com.bottle.app.domain.bottle.Bottle;
import com.bottle.app.infrastructure.api.controller.BottleController;
import com.bottle.app.infrastructure.api.mapper.BottleMapperImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BottleController.class)
@Import({BottleService.class, BottleMapperImpl.class})
class BottleControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BottleRepository bottleRepository;

    @Test
    void createsAndReadsTastingNotesFromOlderClientsWithoutReturningNumericalRatings() throws Exception {
        when(bottleRepository.save(any(Bottle.class))).thenAnswer(invocation -> invocation.getArgument(0));
        mvc.perform(post("/bottle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Domaine du Coteau",
                                  "vintage": 2022,
                                  "type": "RED",
                                  "quantity": 1,
                                  "notes": "Finale épicée.",
                                  "score": 92
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.notes").value("Finale épicée."))
                .andExpect(jsonPath("$.score").doesNotHaveJsonPath());

        ArgumentCaptor<Bottle> saved = ArgumentCaptor.forClass(Bottle.class);
        verify(bottleRepository).save(saved.capture());
        Bottle bottle = saved.getValue();
        when(bottleRepository.findById(bottle.getId())).thenReturn(Optional.of(bottle));

        mvc.perform(get("/bottle/{id}", bottle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes").value("Finale épicée."))
                .andExpect(jsonPath("$.score").doesNotHaveJsonPath());
    }
}
