package ca.hccis.loadsheet.graphql;

import ca.hccis.loadsheet.bo.LoadSheetBO;
import ca.hccis.loadsheet.bo.LoadSheetValidationBO;
import ca.hccis.loadsheet.entity.LoadSheet;
import ca.hccis.loadsheet.repositories.LoadSheetRepository;
import graphql.GraphqlErrorBuilder;
import graphql.execution.DataFetcherResult;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import java.util.List;
import java.util.Map;

/**
 * GraphQL queries and mutation for the load sheets (schema: resources/graphql/loadSheet.graphqls).
 * View them with loadSheets and loadSheetById, add one with createLoadSheet. Try it at /graphiql.
 *
 * @author Kody Verhulp
 * @since 20261204
 */
@Controller
public class LoadSheetGraphQLController {

    private static final Logger logger = LoggerFactory.getLogger(LoadSheetGraphQLController.class);

    private final LoadSheetRepository loadSheetRepository;
    private final SpringValidatorAdapter validator;

    public LoadSheetGraphQLController(LoadSheetRepository loadSheetRepository, Validator validator) {
        this.loadSheetRepository = loadSheetRepository;
        this.validator = new SpringValidatorAdapter(validator);
    }

    /**
     * All the load sheets, most recent flight first.
     *
     * @return the load sheets
     * @author Kody Verhulp
     * @since 20261204
     */
    @QueryMapping
    public List<LoadSheet> loadSheets() {
        return loadSheetRepository.findAllByOrderByFlightDateDescLoadSheetIdDesc();
    }

    /**
     * One load sheet.
     *
     * @param id the load sheet id
     * @return the load sheet, or null if there is no load sheet with that id
     * @author Kody Verhulp
     * @since 20261204
     */
    @QueryMapping
    public LoadSheet loadSheetById(@Argument int id) {
        return loadSheetRepository.findById(id).orElse(null);
    }

    /**
     * Add a load sheet. It is checked with the same rules as the Load Sheets form and the REST
     * service; total weight, CG and status are calculated before it is saved.
     *
     * @param loadSheet   the entries (LoadSheetInput in the schema)
     * @param environment where in the request this field is, for the error
     * @return the saved load sheet, or an error with a message for each field that is not valid
     * @author Kody Verhulp
     * @since 20261204
     */
    @MutationMapping
    public DataFetcherResult<LoadSheet> createLoadSheet(@Argument("input") LoadSheet loadSheet,
                                                        DataFetchingEnvironment environment) {
        BindingResult bindingResult = new BeanPropertyBindingResult(loadSheet, "loadSheet");
        validator.validate(loadSheet, bindingResult);
        Map<String, String> errors = LoadSheetValidationBO.getErrors(loadSheet, bindingResult);
        if (!errors.isEmpty()) {
            logger.info("Load sheet not saved using GraphQL: " + errors);
            return DataFetcherResult.<LoadSheet>newResult()
                    .error(GraphqlErrorBuilder.newError(environment)
                            .errorType(ErrorType.BAD_REQUEST)
                            .message("The load sheet was not saved: " + errors.size() + " field(s) are not valid.")
                            .extensions(Map.of("errors", errors))
                            .build())
                    .build();
        }
        LoadSheetBO.calculate(loadSheet);
        LoadSheet saved = loadSheetRepository.save(loadSheet);
        logger.info("Load sheet " + saved.getLoadSheetId() + " added using GraphQL");
        return DataFetcherResult.<LoadSheet>newResult().data(saved).build();
    }
}
