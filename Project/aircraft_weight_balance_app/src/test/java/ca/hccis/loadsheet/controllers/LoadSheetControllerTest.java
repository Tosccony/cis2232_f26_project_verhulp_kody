package ca.hccis.loadsheet.controllers;

import ca.hccis.loadsheet.entity.LoadSheet;
import ca.hccis.loadsheet.repositories.LoadSheetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.servlet.view.RedirectView;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests the load sheet controller with a mocked repository, so no database is needed.
 * The views are not rendered: only the view names and the model are checked.
 *
 * @author Kody Verhulp
 * @since 20261120
 */
public class LoadSheetControllerTest {

    private LoadSheetRepository repository;
    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {
        repository = mock(LoadSheetRepository.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new LoadSheetController(repository))
                .setViewResolvers((viewName, locale) -> viewName.startsWith("redirect:")
                        ? new RedirectView(viewName.substring("redirect:".length()))
                        : (model, request, response) -> { })
                .build();
    }

    /** The form fields of the worked example from the topic document; each test changes what it needs. */
    private Map<String, String> form() {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("flightDate", "2026-09-01");
        fields.put("tailNumber", "CGKDV");
        fields.put("pilotName", "Alex Martin");
        fields.put("emptyWeight", "1680");
        fields.put("emptyArm", "39.1");
        fields.put("frontSeatWeight", "340");
        fields.put("rearSeatWeight", "190");
        fields.put("baggageWeight", "45");
        fields.put("fuelLoaded", "40");
        return fields;
    }

    private ResultActions submit(Map<String, String> fields) throws Exception {
        MockHttpServletRequestBuilder request = MockMvcRequestBuilders.post("/loadsheet/submit");
        fields.forEach(request::param);
        return mockMvc.perform(request);
    }

    /** The form with one field changed. */
    private Map<String, String> form(String name, String value) {
        Map<String, String> fields = form();
        fields.put(name, value);
        return fields;
    }

    @Test
    public void validAddIsCalculatedAndSaved() throws Exception {
        submit(form()).andExpect(redirectedUrl("/loadsheet"))
                .andExpect(flash().attribute("messageSuccess",
                        org.hamcrest.Matchers.containsString("Total weight 2,495.0 lb, CG 43.26 in, PASS")));

        ArgumentCaptor<LoadSheet> saved = ArgumentCaptor.forClass(LoadSheet.class);
        verify(repository).save(saved.capture());
        assertEquals(2495.0, saved.getValue().getTotalWeight(), 0.01);
        assertEquals("PASS", saved.getValue().getLoadStatus());
    }

    @Test
    public void blankPilotIsNotSavedAndTheFormComesBack() throws Exception {
        submit(form("pilotName", ""))
                .andExpect(view().name("loadsheet/add"))
                .andExpect(model().attributeHasFieldErrors("loadSheet", "pilotName"));
        verify(repository, never()).save(any());
    }

    @Test
    public void futureDateIsNotSaved() throws Exception {
        submit(form("flightDate", LocalDate.now().plusDays(1).toString()))
                .andExpect(view().name("loadsheet/add"))
                .andExpect(model().attributeHasFieldErrors("loadSheet", "flightDate"));
        verify(repository, never()).save(any());
    }

    @Test
    public void fuelOverTheTankCapacityIsNotSaved() throws Exception {
        submit(form("fuelLoaded", "60"))
                .andExpect(view().name("loadsheet/add"))
                .andExpect(model().attributeHasFieldErrors("loadSheet", "fuelLoaded"));
        verify(repository, never()).save(any());
    }

    @Test
    public void searchUsesTheFindByMethodWithTheTrimmedText() throws Exception {
        when(repository.findByTailNumberContainingIgnoreCaseOrPilotNameContainingIgnoreCaseOrderByFlightDateDescLoadSheetIdDesc(
                "kdv", "kdv")).thenReturn(List.of(new LoadSheet()));
        mockMvc.perform(MockMvcRequestBuilders.get("/loadsheet").param("search", "  kdv "))
                .andExpect(view().name("loadsheet/list"))
                .andExpect(model().attribute("search", "kdv"))
                .andExpect(model().attribute("loadSheets", org.hamcrest.Matchers.hasSize(1)));
        verify(repository, never()).findAllByOrderByFlightDateDescLoadSheetIdDesc();
    }

    @Test
    public void blankSearchListsThemAll() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/loadsheet").param("search", " "))
                .andExpect(model().attributeDoesNotExist("search"));
        verify(repository).findAllByOrderByFlightDateDescLoadSheetIdDesc();
    }

    @Test
    public void blankNumberIsNotSaved() throws Exception {
        submit(form("fuelLoaded", ""))
                .andExpect(view().name("loadsheet/add"))
                .andExpect(model().attributeHasFieldErrors("loadSheet", "fuelLoaded"));
        verify(repository, never()).save(any());
    }

    @Test
    public void updateKeepsTheIdAndRecalculates() throws Exception {
        Map<String, String> updated = form("fuelLoaded", "53");
        updated.put("loadSheetId", "7");
        submit(updated)
                .andExpect(redirectedUrl("/loadsheet"));

        ArgumentCaptor<LoadSheet> saved = ArgumentCaptor.forClass(LoadSheet.class);
        verify(repository).save(saved.capture());
        assertEquals(7, saved.getValue().getLoadSheetId());
        assertEquals(2573.0, saved.getValue().getTotalWeight(), 0.01);
        assertEquals("FAIL", saved.getValue().getLoadStatus());
    }

    @Test
    public void deleteRemovesTheLoadSheet() throws Exception {
        when(repository.existsById(3)).thenReturn(true);
        mockMvc.perform(MockMvcRequestBuilders.post("/loadsheet/delete/3")).andExpect(redirectedUrl("/loadsheet"));
        verify(repository).deleteById(3);
    }

    @Test
    public void editOfAMissingLoadSheetGoesBackToTheList() throws Exception {
        when(repository.findById(99)).thenReturn(Optional.empty());
        mockMvc.perform(MockMvcRequestBuilders.get("/loadsheet/edit/99")).andExpect(redirectedUrl("/loadsheet"));
    }

    @Test
    public void addFormStartsWithTodaysDate() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/loadsheet/add"))
                .andExpect(view().name("loadsheet/add"))
                .andExpect(model().attribute("loadSheet", org.hamcrest.Matchers.hasProperty("flightDate",
                        org.hamcrest.Matchers.is(LocalDate.now().toString()))));
    }
}
