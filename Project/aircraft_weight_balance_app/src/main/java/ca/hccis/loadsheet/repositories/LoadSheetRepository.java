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

    /**
     * Search on fields other than the id: the load sheets whose tail number or pilot name contains the text
     * (any case), most recent flight first. Used by the search box on the load sheets list. Spring escapes
     * % and _ in the text, so they are searched for as ordinary characters.
     *
     * @param tailNumber text to find in the tail number
     * @param pilotName  text to find in the pilot name (the list passes the same search text for both)
     * @return the matching load sheets
     * @author Kody Verhulp
     * @since 20261213
     */
    List<LoadSheet> findByTailNumberContainingIgnoreCaseOrPilotNameContainingIgnoreCaseOrderByFlightDateDescLoadSheetIdDesc(
            String tailNumber, String pilotName);
}
