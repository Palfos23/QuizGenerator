package com.quizapp.service;

import com.quizapp.dto.*;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.Athlete;
import com.quizapp.model.AthleteDescription;
import com.quizapp.model.AthletePhoto;
import com.quizapp.model.AthletePool;
import com.quizapp.model.Club;
import com.quizapp.model.Grid;
import com.quizapp.model.GridCandidate;
import com.quizapp.model.GridEntry;
import com.quizapp.repository.AthleteDescriptionRepository;
import com.quizapp.repository.AthletePhotoRepository;
import com.quizapp.repository.AthletePoolRepository;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.ClubRepository;
import com.quizapp.repository.GridRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GridAdminService {

    private final GridRepository gridRepository;
    private final AthleteRepository athleteRepository;
    private final ClubRepository clubRepository;
    private final AthletePoolRepository athletePoolRepository;
    private final AthletePhotoRepository athletePhotoRepository;
    private final AthleteDescriptionRepository athleteDescriptionRepository;
    private final AthleteService athleteService;

    @org.springframework.beans.factory.annotation.Autowired
    private WeeklyGridScheduleService weeklyGridScheduleService;

    public GridAdminService(GridRepository gridRepository, AthleteRepository athleteRepository,
                             ClubRepository clubRepository, AthletePoolRepository athletePoolRepository,
                             AthletePhotoRepository athletePhotoRepository,
                             AthleteDescriptionRepository athleteDescriptionRepository, AthleteService athleteService) {
        this.gridRepository = gridRepository;
        this.athleteRepository = athleteRepository;
        this.clubRepository = clubRepository;
        this.athletePoolRepository = athletePoolRepository;
        this.athletePhotoRepository = athletePhotoRepository;
        this.athleteDescriptionRepository = athleteDescriptionRepository;
        this.athleteService = athleteService;
    }

    @Transactional(readOnly = true)
    public List<GridSummaryDto> findAll() {
        // Grids have no date of their own any more - where each one stands in the weekly pool comes from
        // WeeklyGridSlot instead (see WeeklyGridScheduleService).
        java.time.LocalDate currentWeek = WeeklyGridScheduleService.currentWeek();
        Map<Long, List<java.time.LocalDate>> usesByGrid = weeklyGridScheduleService.usesByGrid();
        return gridRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(Grid::getId).reversed())
                .map(g -> {
                    GridSummaryDto dto = new GridSummaryDto(g.getId(), g.getTitle(), g.getSport(), null,
                            g.getEntries().size(), null, null);
                    List<java.time.LocalDate> uses = usesByGrid.getOrDefault(g.getId(), List.of());
                    List<java.time.LocalDate> past = uses.stream().filter(d -> d.isBefore(currentWeek)).sorted().toList();
                    dto.setTimesUsed(past.size());
                    dto.setLastUsedWeek(past.isEmpty() ? null : past.get(past.size() - 1));
                    dto.setPlannedWeek(uses.stream().filter(d -> !d.isBefore(currentWeek)).min(java.util.Comparator.naturalOrder()).orElse(null));
                    dto.setMaxStrikes(g.getMaxStrikes());
                    dto.setExcludedFromGridBattle(g.isExcludedFromGridBattle());
                    dto.setCanExpire(g.isCanExpire());
                    dto.setEntireCategoryPool(g.isEntireCategoryPool());
                    dto.setUpdatedAt(g.getUpdatedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GridAdminDetailDto getOne(Long id) {
        Grid grid = gridRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + id));
        return toDetailDto(grid);
    }

    // Grids are made without a date: they go into the pool that Ukens grid is drawn from each week (see
    // WeeklyGridScheduleService), so there is no "is this week free" check to make any more.
    @Transactional
    public GridAdminDetailDto create(GridRequest request) {
        Grid grid = new Grid();
        applyRequest(grid, request);
        return toDetailDto(gridRepository.save(grid));
    }

    @Transactional
    public GridAdminDetailDto update(Long id, GridRequest request) {
        Grid grid = gridRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke grid med id " + id));
        applyRequest(grid, request);
        return toDetailDto(gridRepository.save(grid));
    }

    @Transactional
    public void delete(Long id) {
        if (!gridRepository.existsById(id)) {
            throw new ResourceNotFoundException("Fant ikke grid med id " + id);
        }
        gridRepository.deleteById(id);
    }

    private void applyRequest(Grid grid, GridRequest request) {
        grid.setTitle(request.getTitle());
        grid.setTheme(request.getTheme());
        grid.setSport(request.getSport());
        grid.setMaxStrikes(request.getMaxStrikes());
        grid.setSortAscending(request.isSortAscending());
        grid.setRanked(request.isRanked());
        grid.setExcludedFromGridBattle(request.isExcludedFromGridBattle());
        grid.setCanExpire(request.isCanExpire());
        grid.setRevealMode(request.getRevealMode() != null
                ? Grid.RevealMode.valueOf(request.getRevealMode())
                : Grid.RevealMode.PHOTO);
        grid.setFitImages(request.isFitImages());
        grid.setEntireCategoryPool(request.isEntireCategoryPool());
        grid.setUpdatedAt(java.time.Instant.now());

        if (request.getLinkedPoolIds() != null && !request.getLinkedPoolIds().isEmpty()) {
            List<AthletePool> pools = athletePoolRepository.findAllById(request.getLinkedPoolIds());
            Set<AthletePool> merged = new HashSet<>(grid.getLinkedPools());
            merged.addAll(pools);
            grid.setLinkedPools(merged);
        }

        // Single batch fetch instead of one query per athlete - looking each one
        // up individually is exactly the kind of thing that gets slower the bigger
        // the candidate pool is, which matches what a large grid was experiencing.
        // Deduplicated defensively - a repeated id here would otherwise make the
        // same reused GridCandidate get processed twice below. Empty (not null)
        // when entireCategoryPool is on - the frontend sends nothing for it in
        // that mode, since there's no explicit pool to build.
        List<Long> candidateAthleteIds = request.getCandidateAthleteIds() == null
                ? List.of()
                : request.getCandidateAthleteIds().stream().distinct().collect(Collectors.toList());
        if (!request.isEntireCategoryPool() && candidateAthleteIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Legg til minst én kandidat, eller slå på \"alle emner i denne kategorien\".");
        }
        List<Athlete> foundAthletes = athleteRepository.findAllById(candidateAthleteIds);
        Map<Long, Athlete> athleteById = foundAthletes.stream()
                .collect(Collectors.toMap(Athlete::getId, a -> a));
        if (athleteById.size() != candidateAthleteIds.size()) {
            List<Long> missing = candidateAthleteIds.stream()
                    .filter(id -> !athleteById.containsKey(id))
                    .collect(Collectors.toList());
            throw new IllegalArgumentException("Fant ikke emne med id(er) " + missing);
        }

        if (request.isEntireCategoryPool()) {
            // No explicit candidate rows at all - GridPlayService.searchCandidates()
            // queries every Athlete in this grid's sport live instead. Clearing here
            // also reclaims storage for a grid that's switching INTO this mode from
            // an explicit candidate list it had before.
            grid.setCandidates(Set.of());
        } else {
            // Reuse existing candidate rows for athletes that are still in the pool -
            // deleting and recreating every single one on every save (even when nothing
            // changed) is what made saving slow with a large candidate pool.
            Map<Long, GridCandidate> existingCandidateByAthleteId = grid.getCandidates().stream()
                    .collect(Collectors.toMap(c -> c.getAthlete().getId(), c -> c, (a, b) -> a));

            Set<GridCandidate> candidates = candidateAthleteIds.stream()
                    .map(athleteId -> {
                        GridCandidate c = existingCandidateByAthleteId.getOrDefault(athleteId, new GridCandidate());
                        c.setAthlete(athleteById.get(athleteId));
                        return c;
                    })
                    .collect(Collectors.toSet());
            if (candidates.stream().anyMatch(c -> c.getAthlete() == null)) {
                throw new IllegalStateException("Intern feil ved bygging av kandidatlisten - prøv å lagre på nytt.");
            }
            grid.setCandidates(candidates);
        }

        // Match against existing entries by athlete so a routine hint/value edit
        // preserves each entry's id - solvedEntryIds on every player's saved
        // GridAttempt references these ids, so recreating them from scratch here
        // would silently disconnect everyone's progress on this grid.
        Map<Long, GridEntry> existingByAthleteId = grid.getEntries().stream()
                .collect(Collectors.toMap(e -> e.getAthlete().getId(), e -> e, (a, b) -> a));

        int index = 0;
        Set<GridEntry> entries = new HashSet<>();
        for (GridEntryInputDto input : request.getEntries()) {
            Athlete athlete = athleteById.get(input.getAthleteId());
            if (athlete == null) {
                // allow an entry's athlete even if the admin forgot to also list it as a
                // candidate - fetch it directly rather than rejecting the whole grid
                athlete = athleteRepository.findById(input.getAthleteId())
                        .orElseThrow(() -> new IllegalArgumentException("Fant ikke emne med id " + input.getAthleteId()));
            }
            GridEntry entry = existingByAthleteId.getOrDefault(input.getAthleteId(), new GridEntry());
            entry.setAthlete(athlete);
            entry.setHintLabel(input.getHintLabel());
            if (request.isRanked()) {
                if (input.getHintValue() == null) {
                    throw new IllegalArgumentException(
                            "'" + athlete.getName() + "' mangler en hintverdi - kreves for et rangert grid.");
                }
                entry.setHintValue(input.getHintValue());
            } else {
                // Unranked grids don't sort or display a number at all - force
                // null here rather than trust the payload, so a stale value
                // from before an admin switched a grid to unranked can't
                // linger unused in the database.
                entry.setHintValue(null);
            }
            entry.setOrderIndex(index++);

            if (input.getClubId() != null) {
                Club club = clubRepository.findById(input.getClubId())
                        .orElseThrow(() -> new IllegalArgumentException("Fant ikke klubb med id " + input.getClubId()));
                entry.setClub(club);
            } else {
                entry.setClub(null);
            }
            entry.setShowLogo(input.getShowLogo());
            entry.setUseOwnPhotoAsLogo(input.isUseOwnPhotoAsLogo());

            if (input.getSelectedPhotoId() != null) {
                final Athlete entryAthlete = athlete;
                AthletePhoto photo = athletePhotoRepository.findById(input.getSelectedPhotoId())
                        .filter(p -> p.getAthlete().getId().equals(entryAthlete.getId()))
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Det bildet hører ikke til '" + entryAthlete.getName() + "'."));
                entry.setSelectedPhoto(photo);
            } else {
                entry.setSelectedPhoto(null);
            }

            if (input.getSelectedDescriptionId() != null) {
                final Athlete entryAthlete = athlete;
                AthleteDescription description = athleteDescriptionRepository.findById(input.getSelectedDescriptionId())
                        .filter(d -> d.getAthlete().getId().equals(entryAthlete.getId()))
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Den beskrivelsen hører ikke til '" + entryAthlete.getName() + "'."));
                entry.setSelectedDescription(description);
            } else {
                entry.setSelectedDescription(null);
            }

            entries.add(entry);
        }
        grid.setEntries(entries);
    }

    private GridAdminDetailDto toDetailDto(Grid grid) {
        GridAdminDetailDto dto = new GridAdminDetailDto();
        dto.setId(grid.getId());
        dto.setTitle(grid.getTitle());
        dto.setTheme(grid.getTheme());
        dto.setSport(grid.getSport());
        dto.setMaxStrikes(grid.getMaxStrikes());
        dto.setSortAscending(grid.isSortAscending());
        dto.setRanked(grid.isRanked());
        dto.setExcludedFromGridBattle(grid.isExcludedFromGridBattle());
        dto.setCanExpire(grid.isCanExpire());
        dto.setRevealMode(grid.getRevealMode().name());
        dto.setFitImages(grid.isFitImages());
        dto.setEntireCategoryPool(grid.isEntireCategoryPool());

        // Batch-convert every distinct athlete across both candidates and
        // entries in one call (one query for all their photos combined),
        // then build both lists from a lookup map - avoids querying photos
        // once per candidate/entry, which was genuinely slow for a grid with
        // hundreds of candidates.
        java.util.Set<Athlete> distinctAthletes = new java.util.LinkedHashSet<>();
        grid.getCandidates().forEach(c -> distinctAthletes.add(c.getAthlete()));
        grid.getEntries().forEach(e -> distinctAthletes.add(e.getAthlete()));
        Map<Long, AthleteDto> athleteDtoById = athleteService.toDtosWithPhotos(new java.util.ArrayList<>(distinctAthletes)).stream()
                .collect(Collectors.toMap(AthleteDto::getId, a -> a));

        dto.setCandidates(grid.getCandidates().stream()
                .map(c -> athleteDtoById.get(c.getAthlete().getId()))
                .collect(Collectors.toList()));
        dto.setEntries(grid.getEntries().stream()
                .map(e -> new GridAdminDetailDto.EntryDetail(
                        e.getId(), athleteDtoById.get(e.getAthlete().getId()), e.getHintLabel(), e.getHintValue(),
                        e.getClub() != null ? ClubService.toDto(e.getClub()) : null, e.isShowLogo(),
                        e.isUseOwnPhotoAsLogo(), e.getSelectedPhoto() != null ? e.getSelectedPhoto().getId() : null,
                        e.getSelectedDescription() != null ? e.getSelectedDescription().getId() : null))
                .collect(Collectors.toList()));
        return dto;
    }
}
