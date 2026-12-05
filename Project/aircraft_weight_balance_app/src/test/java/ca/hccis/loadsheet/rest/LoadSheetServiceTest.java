package ca.hccis.loadsheet.rest;

import ca.hccis.loadsheet.entity.LoadSheet;
import ca.hccis.loadsheet.repositories.LoadSheetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests the load sheet REST services with a mocked repository, so no database is needed. The
 * requests go through Spring MVC (MockMvc), so the JSON, the validation and the response codes are
 * the same as a real call.
 *
 * @author Kody Verhulp
 * @since 20261204
 */
public class LoadSheetServiceTest {

    private static final String PATH = "/api/LoadSheetService/v1/loadSheets";

    private LoadSheetRepository repository;
    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {
        repository = mock(LoadSheetRepository.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new LoadSheetService(repository)).build();
    }

    /**
     * The worked example from the topic document as JSON, with one value swapped in.
     */
    private static String json(String flightDate, String pilotName, double fuelLoaded) {
        return """
                {"flightDate": "%s", "tailNumber": "CGKDV", "pilotName": "%s",
                 "emptyWeight": 1680, "emptyArm": 39.1, "frontSeatWeight": 340,
                 "rearSeatWeight": 190, "baggageWeight": 45, "fuelLoaded": %s}
                """.formatted(flightDate, pilotName, fuelLoaded);
    }

    private ResultActions post(String body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(PATH)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    public void postValidLoadSheetIsCalculatedSavedAndReturns201() throws Exception {
        when(repository.save(any(LoadSheet.class))).thenAnswer(invocation -> {
            LoadSheet saved = invocation.getArgument(0);
            saved.setLoadSheetId(8);
            return saved;
        });

        post(json("2026-09-01", "Alex Martin", 40))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", PATH + "/8"))
                .andExpect(jsonPath("$.loadSheetId").value(8))
                .andExpect(jsonPath("$.totalWeight").value(2495.0))
                .andExpect(jsonPath("$.loadStatus").value("PASS"));

        ArgumentCaptor<LoadSheet> saved = ArgumentCaptor.forClass(LoadSheet.class);
        verify(repository).save(saved.capture());
        assertEquals(43.26, saved.getValue().getCentreOfGravity(), 0.01);
    }

    @Test
    public void postInvalidLoadSheetReturns400WithTheMessagesAndIsNotSaved() throws Exception {
        String tomorrow = LocalDate.now().plusDays(1).toString();

        post(json(tomorrow, "", -5))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.pilotName").value("is required"))
                .andExpect(jsonPath("$.errors.fuelLoaded").value("can not be negative"))
                .andExpect(jsonPath("$.errors.flightDate").value("can not be in the future"));

        verify(repository, never()).save(any());
    }

    @Test
    public void postThatIsNotJsonReturns400() throws Exception {
        post("{\"fuelLoaded\": \"full\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid load sheet"));
        verify(repository, never()).save(any());
    }

    @Test
    public void getOneThatDoesNotExistReturns404() throws Exception {
        when(repository.findById(99)).thenReturn(Optional.empty());
        mockMvc.perform(MockMvcRequestBuilders.get(PATH + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Load sheet 99 could not be found."));
    }
}
