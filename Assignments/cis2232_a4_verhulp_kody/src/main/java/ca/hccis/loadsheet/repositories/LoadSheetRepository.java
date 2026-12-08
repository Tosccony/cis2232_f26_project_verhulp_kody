package ca.hccis.loadsheet.repositories;

import ca.hccis.loadsheet.entity.LoadSheet;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the load_sheet table. findAll, findById, save and deleteById
 * are written by Spring; the derived method below is built from its name.
 *
 * @author Kody Verhulp
 * @since 20261120
 */
@Repository
public interface LoadSheetRepository extends CrudRepository<LoadSheet, Integer> {

    /**
     * All load sheets, most recent flight first.
     *
     * @return the load sheets
     * @author Kody Verhulp
     * @since 20261120
     */
    List<LoadSheet> findAllByOrderByFlightDateDescLoadSheetIdDesc();
}
