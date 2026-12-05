package ca.hccis.loadsheet.rest;

import ca.hccis.loadsheet.entity.LoadSheet;
import ca.hccis.loadsheet.repositories.LoadSheetRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The load sheet service secured with OAuth. Everything under /apisecure/ needs a valid Google ID
 * token (a JWT) in the header "Authorization: Bearer [token]" (see SecurityConfig). With a valid
 * token the load sheets are returned; with no token, or one that is expired, changed or not from
 * Google, Spring Security answers 401 Unauthorized before this class is called.
 *
 * @author Kody Verhulp
 * @since 20261204
 */
@RestController
@Tag(name = "Load Sheet Service (secured)", description = "Needs a Google ID token: use Authorize first")
@SecurityScheme(name = LoadSheetSecureService.SECURITY_SCHEME, type = SecuritySchemeType.HTTP,
        scheme = "bearer", bearerFormat = "JWT", description = "A Google ID token (JWT)")
@RequestMapping("/apisecure/LoadSheetService/v1/loadSheets")
public class LoadSheetSecureService {

    public static final String SECURITY_SCHEME = "googleIdToken";

    private static final Logger logger = LoggerFactory.getLogger(LoadSheetSecureService.class);

    private final LoadSheetRepository loadSheetRepository;

    @Autowired
    public LoadSheetSecureService(LoadSheetRepository loadSheetRepository) {
        this.loadSheetRepository = loadSheetRepository;
    }

    /**
     * Get all the load sheets, most recent flight first, for a signed in user.
     *
     * @param jwt the verified Google ID token (Spring Security has already checked it)
     * @return 200 with the load sheets
     * @author Kody Verhulp
     * @since 20261204
     */
    @Operation(summary = "Get all the load sheets (needs a valid Google ID token)",
            security = @SecurityRequirement(name = SECURITY_SCHEME))
    @ApiResponse(responseCode = "200", description = "The token is valid; the load sheets",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = LoadSheet.class))))
    @ApiResponse(responseCode = "401", description = "No token, or the token is not valid", content = @Content)
    @GetMapping
    public ResponseEntity<List<LoadSheet>> getAll(@AuthenticationPrincipal Jwt jwt) {
        logger.info("Secured load sheet service called by " + jwt.getClaimAsString("email"));
        return ResponseEntity.ok(loadSheetRepository.findAllByOrderByFlightDateDescLoadSheetIdDesc());
    }
}
