package ca.hccis.loadsheet.rest;

import ca.hccis.loadsheet.bo.LoadSheetBO;
import ca.hccis.loadsheet.bo.LoadSheetValidationBO;
import ca.hccis.loadsheet.entity.LoadSheet;
import ca.hccis.loadsheet.repositories.LoadSheetRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST services for the load sheets: get all, get one, add, update and delete. The path follows the
 * class standard: /api/[Entity]Service/v1/[entities].
 * <p>
 * Every add and update is checked with the same rules as the Load Sheets form (the annotations on
 * LoadSheet plus LoadSheetValidationBO). Invalid data gets 400 Bad Request with a message for each
 * field and nothing is saved. totalWeight, centreOfGravity and loadStatus are always calculated by
 * LoadSheetBO; values sent for them are ignored.
 *
 * @author Kody Verhulp
 * @since 20261204
 */
@RestController
@OpenAPIDefinition(info = @Info(title = "Aircraft Weight and Balance API", version = "1",
        description = "Services to work with the Cessna 172S weight and balance load sheets"))
@Tag(name = "Load Sheet Service", description = "Get, add, update and delete load sheets")
@RequestMapping(LoadSheetService.PATH)
public class LoadSheetService {

    public static final String PATH = "/api/LoadSheetService/v1/loadSheets";

    private static final Logger logger = LoggerFactory.getLogger(LoadSheetService.class);

    private final LoadSheetRepository loadSheetRepository;

    @Autowired
    public LoadSheetService(LoadSheetRepository loadSheetRepository) {
        this.loadSheetRepository = loadSheetRepository;
    }

    /**
     * Get all the load sheets, most recent flight first.
     *
     * @return 200 with the load sheets, or 204 No Content when there are none
     * @author Kody Verhulp
     * @since 20261204
     */
    @Operation(summary = "Get all the load sheets", description = "Most recent flight first.")
    @ApiResponse(responseCode = "200", description = "The load sheets",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = LoadSheet.class))))
    @ApiResponse(responseCode = "204", description = "There are no load sheets", content = @Content)
    @GetMapping
    public ResponseEntity<List<LoadSheet>> getAll() {
        List<LoadSheet> loadSheets = loadSheetRepository.findAllByOrderByFlightDateDescLoadSheetIdDesc();
        if (loadSheets.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(loadSheets);
    }

    /**
     * Get one load sheet.
     *
     * @param id the load sheet id
     * @return 200 with the load sheet, or 404 Not Found
     * @author Kody Verhulp
     * @since 20261204
     */
    @Operation(summary = "Get one load sheet")
    @ApiResponse(responseCode = "200", description = "The load sheet",
            content = @Content(schema = @Schema(implementation = LoadSheet.class)))
    @ApiResponse(responseCode = "404", description = "There is no load sheet with that id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@Parameter(description = "Load sheet id", example = "1")
                                          @PathVariable int id) {
        Optional<LoadSheet> loadSheet = loadSheetRepository.findById(id);
        if (loadSheet.isEmpty()) {
            return notFound(id);
        }
        return ResponseEntity.ok(loadSheet.get());
    }

    /**
     * Add a load sheet. Any loadSheetId sent is ignored, so a post always adds a new load sheet.
     *
     * @param loadSheet     the load sheet entries
     * @param bindingResult the validation results
     * @return 201 Created with the saved load sheet (calculated fields filled in) and its url in the
     * Location header, or 400 Bad Request with the messages when the data is not valid
     * @author Kody Verhulp
     * @since 20261204
     */
    @Operation(summary = "Add a load sheet",
            description = "Total weight, CG and PASS/FAIL are calculated. Invalid data returns 400 and is not saved.")
    @ApiResponse(responseCode = "201", description = "Added; the body is the saved load sheet",
            content = @Content(schema = @Schema(implementation = LoadSheet.class)))
    @ApiResponse(responseCode = "400", description = "Invalid data; errors has a message for each field",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody LoadSheet loadSheet, BindingResult bindingResult) {
        loadSheet.setLoadSheetId(0);
        ResponseEntity<Object> invalid = validate(loadSheet, bindingResult);
        if (invalid != null) {
            return invalid;
        }
        LoadSheetBO.calculate(loadSheet);
        LoadSheet saved = loadSheetRepository.save(loadSheet);
        logger.info("Load sheet " + saved.getLoadSheetId() + " added using the REST service");
        return ResponseEntity.created(URI.create(PATH + "/" + saved.getLoadSheetId())).body(saved);
    }

    /**
     * Update a load sheet. The id in the path is used; any loadSheetId in the body is ignored.
     *
     * @param id            the load sheet to update
     * @param loadSheet     the new entries
     * @param bindingResult the validation results
     * @return 200 with the saved load sheet, 400 Bad Request when the data is not valid, or 404 Not Found
     * @author Kody Verhulp
     * @since 20261204
     */
    @Operation(summary = "Update a load sheet",
            description = "Total weight, CG and PASS/FAIL are recalculated. Invalid data returns 400 and is not saved.")
    @ApiResponse(responseCode = "200", description = "Updated; the body is the saved load sheet",
            content = @Content(schema = @Schema(implementation = LoadSheet.class)))
    @ApiResponse(responseCode = "400", description = "Invalid data; errors has a message for each field",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "There is no load sheet with that id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@Parameter(description = "Load sheet id", example = "1") @PathVariable int id,
                                         @Valid @RequestBody LoadSheet loadSheet, BindingResult bindingResult) {
        if (!loadSheetRepository.existsById(id)) {
            return notFound(id);
        }
        ResponseEntity<Object> invalid = validate(loadSheet, bindingResult);
        if (invalid != null) {
            return invalid;
        }
        loadSheet.setLoadSheetId(id);
        LoadSheetBO.calculate(loadSheet);
        logger.info("Load sheet " + id + " updated using the REST service");
        return ResponseEntity.ok(loadSheetRepository.save(loadSheet));
    }

    /**
     * Delete a load sheet.
     *
     * @param id the load sheet to delete
     * @return 200 when deleted, or 404 Not Found
     * @author Kody Verhulp
     * @since 20261204
     */
    @Operation(summary = "Delete a load sheet")
    @ApiResponse(responseCode = "200", description = "Deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "There is no load sheet with that id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@Parameter(description = "Load sheet id", example = "1")
                                         @PathVariable int id) {
        if (!loadSheetRepository.existsById(id)) {
            return notFound(id);
        }
        loadSheetRepository.deleteById(id);
        logger.info("Load sheet " + id + " deleted using the REST service");
        return ResponseEntity.ok().build();
    }

    /**
     * A body that isn't JSON, or a number sent as text such as "fuelLoaded": "full", can't be turned
     * into a LoadSheet at all. Answer 400 with a message instead of Spring's empty 400.
     *
     * @param exception what Spring couldn't read
     * @return 400 Bad Request
     * @author Kody Verhulp
     * @since 20261204
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> unreadableBody(HttpMessageNotReadableException exception) {
        logger.info("REST request body could not be read: " + exception.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "The body must be a load sheet in JSON, with numbers for the weights, arm and fuel.");
        problem.setTitle("Invalid load sheet");
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * Add the flight date check to the annotation checks, then answer 400 if anything failed.
     *
     * @param loadSheet     the load sheet sent
     * @param bindingResult the annotation checks
     * @return 400 Bad Request with a message for each field, or null when the load sheet is valid
     * @author Kody Verhulp
     * @since 20261204
     */
    private ResponseEntity<Object> validate(LoadSheet loadSheet, BindingResult bindingResult) {
        Map<String, String> errors = LoadSheetValidationBO.getErrors(loadSheet, bindingResult);
        if (errors.isEmpty()) {
            return null;
        }
        logger.info("Load sheet not saved using the REST service: " + errors);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "The load sheet was not saved: " + errors.size() + " field(s) are not valid.");
        problem.setTitle("Invalid load sheet");
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * 404 Not Found with a message naming the id.
     *
     * @param id the load sheet id that was asked for
     * @return 404 Not Found
     * @author Kody Verhulp
     * @since 20261204
     */
    private static ResponseEntity<Object> notFound(int id) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "Load sheet " + id + " could not be found.");
        problem.setTitle("Load sheet not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }
}
