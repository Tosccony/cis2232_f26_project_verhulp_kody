package ca.hccis.loadsheet.controllers;

import ca.hccis.loadsheet.bo.LoadSheetBO;
import ca.hccis.loadsheet.bo.LoadSheetValidationBO;
import ca.hccis.loadsheet.entity.LoadSheet;
import ca.hccis.loadsheet.repositories.LoadSheetRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Controller to administer the load sheets: list, add, update and delete, using Spring Data JPA.
 *
 * @author Kody Verhulp
 * @since 20261120
 */
@Controller
@RequestMapping("/loadsheet")
public class LoadSheetController {

    private static final Logger logger = LoggerFactory.getLogger(LoadSheetController.class);

    private final LoadSheetRepository loadSheetRepository;

    /**
     * Spring passes in the repository it built for the load_sheet table.
     *
     * @param loadSheetRepository the Spring Data JPA repository for load sheets
     * @author Kody Verhulp
     * @since 20261120
     */
    @Autowired
    public LoadSheetController(LoadSheetRepository loadSheetRepository) {
        this.loadSheetRepository = loadSheetRepository;
    }

    /**
     * List the load sheets, most recent flight first. With search text, only the load sheets whose tail
     * number or pilot name contains it are listed (Sprint 5: search by a field other than the id).
     *
     * @param search text to look for in the tail number or pilot name; blank or missing lists them all
     * @param model  holds the load sheets, and the search text when there is one
     * @return the list view
     * @author Kody Verhulp
     * @since 20261120
     */
    @GetMapping("")
    public String list(@RequestParam(required = false) String search, Model model) {
        if (search == null || search.isBlank()) {
            model.addAttribute("loadSheets", loadSheetRepository.findAllByOrderByFlightDateDescLoadSheetIdDesc());
        } else {
            search = search.trim();
            model.addAttribute("loadSheets", loadSheetRepository
                    .findByTailNumberContainingIgnoreCaseOrPilotNameContainingIgnoreCaseOrderByFlightDateDescLoadSheetIdDesc(
                            search, search));
            model.addAttribute("search", search);
        }
        return "loadsheet/list";
    }

    /**
     * Show the form with a blank load sheet. The flight date starts as today.
     *
     * @param model holds the new load sheet for the form
     * @return the add/update view
     * @author Kody Verhulp
     * @since 20261120
     */
    @GetMapping("/add")
    public String add(Model model) {
        LoadSheet loadSheet = new LoadSheet();
        loadSheet.setFlightDate(LocalDate.now().toString());
        model.addAttribute("loadSheet", loadSheet);
        return "loadsheet/add";
    }

    /**
     * Show the form filled in with an existing load sheet.
     *
     * @param id                 the load sheet to update
     * @param model              holds the load sheet for the form
     * @param redirectAttributes carries the message back to the list when the load sheet doesn't exist
     * @return the add/update view, or the list with a message if there is no such load sheet
     * @author Kody Verhulp
     * @since 20261120
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        Optional<LoadSheet> loadSheet = loadSheetRepository.findById(id);
        if (loadSheet.isEmpty()) {
            redirectAttributes.addFlashAttribute("messageError", "Load sheet " + id + " could not be found");
            return "redirect:/loadsheet";
        }
        model.addAttribute("loadSheet", loadSheet.get());
        return "loadsheet/add";
    }

    /**
     * Process the add and the update form. A load sheet with no id is added, one with an id is updated.
     * If the entries are not valid (annotations or business rules) the form is shown again with the messages.
     *
     * @param loadSheet          what the user entered
     * @param bindingResult      the validation results
     * @param redirectAttributes carries the confirmation message, with the calculated details, to the list
     * @return the list when saved, otherwise the form
     * @author Kody Verhulp
     * @since 20261120
     */
    @PostMapping("/submit")
    public String submit(@Valid @ModelAttribute("loadSheet") LoadSheet loadSheet, BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {

        //Business rules the annotations can't check: real date not in the future, fuel within tank capacity
        LoadSheetValidationBO.validate(loadSheet, bindingResult);
        if (bindingResult.hasErrors()) {
            logger.info("Load sheet not saved: " + bindingResult.getErrorCount() + " validation error(s)");
            return "loadsheet/add";
        }

        //totalWeight, centreOfGravity and loadStatus are calculated, never typed in
        LoadSheetBO.calculate(loadSheet);
        boolean added = loadSheet.getLoadSheetId() == 0;
        loadSheetRepository.save(loadSheet);
        //Show the calculated details to the user, not just the status
        redirectAttributes.addFlashAttribute("messageSuccess",
                String.format("Load sheet %s: %s on %s. Total weight %,.1f lb, CG %.2f in, %s",
                        added ? "added" : "updated", loadSheet.getTailNumber(), loadSheet.getFlightDate(),
                        loadSheet.getTotalWeight(), loadSheet.getCentreOfGravity(), loadSheet.getLoadStatus()));
        return "redirect:/loadsheet";
    }

    /**
     * Delete a load sheet. A post, not a link, so a page being prefetched can't delete anything.
     *
     * @param id                 the load sheet to delete
     * @param redirectAttributes carries the deleted or not found message to the list
     * @return redirect to the list
     * @author Kody Verhulp
     * @since 20261120
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, RedirectAttributes redirectAttributes) {
        if (loadSheetRepository.existsById(id)) {
            loadSheetRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("messageSuccess", "Load sheet " + id + " deleted");
        } else {
            redirectAttributes.addFlashAttribute("messageError", "Load sheet " + id + " could not be found");
        }
        return "redirect:/loadsheet";
    }
}
