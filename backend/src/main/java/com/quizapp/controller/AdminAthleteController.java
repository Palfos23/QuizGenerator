package com.quizapp.controller;

import com.quizapp.dto.AthleteDto;
import com.quizapp.service.AthleteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/athletes")
public class AdminAthleteController {

    private final AthleteService athleteService;

    public AdminAthleteController(AthleteService athleteService) {
        this.athleteService = athleteService;
    }

    @GetMapping
    public List<AthleteDto> search(
            @RequestParam(required = false) String sport,
            @RequestParam(required = false) String team,
            @RequestParam(required = false) String name) {
        return athleteService.search(sport, team, name);
    }

    @PostMapping
    public ResponseEntity<AthleteDto> create(@Valid @RequestBody AthleteDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(athleteService.create(dto));
    }

    // Used by Bullseye/501's "add these as subjects" prompt for names a bulk/CSV
    // import didn't find - see AthleteService#createBulk.
    @PostMapping("/bulk")
    public ResponseEntity<List<AthleteDto>> createBulk(@Valid @RequestBody List<@Valid AthleteDto> dtos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(athleteService.createBulk(dtos));
    }

    @PutMapping("/{id}")
    public AthleteDto update(@PathVariable Long id, @Valid @RequestBody AthleteDto dto) {
        return athleteService.update(id, dto);
    }

    // The subjects page's "import Norwegian names": [{id, nameNo}, ...] - only the Norwegian names change.
    @PutMapping("/norwegian-names")
    public java.util.Map<String, Integer> updateNorwegianNames(@RequestBody List<AthleteDto> names) {
        return java.util.Map.of("changed", athleteService.updateNorwegianNames(names));
    }

        // Data-quality scan for the "Duplicate subjects" Insights page - see
    // AthleteService#findDuplicateGroups for the actual detection logic.
    @GetMapping("/duplicates")
    public List<com.quizapp.dto.AthleteDuplicateGroupDto> duplicates(
            @RequestParam(required = false) String sport,
            @RequestParam(defaultValue = "0") int maxDistance) {
        return athleteService.findDuplicateGroups(sport, maxDistance);
    }

    // Every quiz (Grid, Starting XI, Bullseye, 501, Imposter, Penalty Shootout)
    // that references this subject - see AthleteService#findUsage. Kept at the
    // old "/grid-usage" path name would be misleading now that it covers every
    // game type, hence the rename to "/usage".
    /** One subject as stored - the editors that open the subject form from a game only know part of it (no Norwegian name). */
    @GetMapping("/{id}")
    public AthleteDto get(@PathVariable Long id) {
        return athleteService.get(id);
    }

    @GetMapping("/{id}/usage")
    public List<com.quizapp.dto.AthleteUsageDto> usage(@PathVariable Long id) {
        return athleteService.findUsage(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                        @RequestParam(defaultValue = "false") boolean force) {
        athleteService.delete(id, force);
        return ResponseEntity.noContent().build();
    }
}
