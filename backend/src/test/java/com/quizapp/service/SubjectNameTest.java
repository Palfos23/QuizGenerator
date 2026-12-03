package com.quizapp.service;

import com.quizapp.dto.AthleteDto;
import com.quizapp.repository.AthleteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Subjects are stored with their English name; a Norwegian one is kept only where it differs, and players can
// search and answer with either.
@SpringBootTest
class SubjectNameTest {

    @Autowired
    private AthleteService athleteService;
    @Autowired
    private SubjectNameService subjectNameService;
    @Autowired
    private AthleteRepository athleteRepository;

    private AthleteDto subject(String name, String nameNo, String sport) {
        AthleteDto dto = new AthleteDto();
        dto.setName(name);
        dto.setNameNo(nameNo);
        dto.setSport(sport);
        return athleteService.create(dto);
    }

    @Test
    void aNorwegianNameIsKeptOnlyWhenItDiffers() {
        String sport = "Film-" + System.nanoTime();
        assertThat(subject("Titanic " + sport, "  ", sport).getNameNo()).isNull();
        assertThat(subject("Alien " + sport, "Alien " + sport, sport).getNameNo()).isNull();
        assertThat(subject("The Godfather " + sport, " Gudfaren " + sport + " ", sport).getNameNo()).isEqualTo("Gudfaren " + sport);
    }

    @Test
    void theNorwegianNameIsListedAndLeadsBackToTheEnglishOne() {
        String sport = "Film-" + System.nanoTime();
        subject("Spirited Away " + sport, "Chihiro og heksene " + sport, sport);

        assertThat(subjectNameService.pairs())
                .contains(new SubjectNameService.NamePair("Spirited Away " + sport, "Chihiro og heksene " + sport));
        assertThat(subjectNameService.toBaseName("chihiro og heksene " + sport.toLowerCase())).isEqualTo("Spirited Away " + sport);
        assertThat(subjectNameService.toBaseName("Something else")).isEqualTo("Something else");
    }

    @Test
    void aSearchFindsTheSubjectByEitherName() {
        String sport = "Film-" + System.nanoTime();
        subject("The Lord of the Rings " + sport, "Ringenes herre " + sport, sport);

        assertThat(athleteRepository.searchBySportAndEitherName(sport, "ringenes")).hasSize(1);
        assertThat(athleteRepository.searchBySportAndEitherName(sport, "lord of")).hasSize(1);
        assertThat(athleteService.search(sport, null, "HERRE")).hasSize(1);
    }

    @Test
    void norwegianNamesCanBeSetInBulkAndRemoved() {
        String sport = "Country-" + System.nanoTime();
        AthleteDto norway = subject("Norway " + sport, null, sport);
        AthleteDto sweden = subject("Sweden " + sport, "Sverige " + sport, sport);

        AthleteDto setNorway = new AthleteDto();
        setNorway.setId(norway.getId());
        setNorway.setNameNo("Norge " + sport);
        AthleteDto clearSweden = new AthleteDto();
        clearSweden.setId(sweden.getId());
        clearSweden.setNameNo("");

        assertThat(athleteService.updateNorwegianNames(List.of(setNorway, clearSweden))).isEqualTo(2);
        assertThat(subjectNameService.toBaseName("Norge " + sport)).isEqualTo("Norway " + sport);
        assertThat(subjectNameService.toBaseName("Sverige " + sport)).isEqualTo("Sverige " + sport);
    }
}
