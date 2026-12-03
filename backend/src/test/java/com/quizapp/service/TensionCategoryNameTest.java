package com.quizapp.service;

import com.quizapp.dto.TensionCategoryNameDto;
import com.quizapp.model.TensionQuestion;
import com.quizapp.repository.TensionQuestionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Tension main categories keep their stored value for filtering; only the shown name is Norwegian/English.
@SpringBootTest
class TensionCategoryNameTest {

    @Autowired
    private TensionCategoryNameService service;
    @Autowired
    private TensionQuestionRepository questionRepository;

    private void question(String mainCategory) {
        TensionQuestion q = new TensionQuestion();
        q.setTitle("Q " + System.nanoTime());
        q.setMainCategory(mainCategory);
        questionRepository.save(q);
    }

    private TensionCategoryNameDto find(String value) {
        return service.findAll().stream().filter(d -> d.value().equals(value)).findFirst().orElseThrow();
    }

    @Test
    void knownCategoriesGetANorwegianDefaultAndUnknownOnesKeepTheirValue() {
        assertThat(TensionCategoryNameService.resolve("TV & Movies", null))
                .isEqualTo(new TensionCategoryNameDto("TV & Movies", "TV og film", "TV & Movies"));
        assertThat(TensionCategoryNameService.resolve("Football", null).nameNo()).isEqualTo("Fotball");
        assertThat(TensionCategoryNameService.resolve("Board games", null))
                .isEqualTo(new TensionCategoryNameDto("Board games", "Board games", "Board games"));
    }

    @Test
    void savedNamesWinAndBlankFallsBackToTheDefault() {
        String value = "Cats-" + System.nanoTime();
        question(value);
        assertThat(find(value).nameNo()).isEqualTo(value);

        service.save(List.of(new TensionCategoryNameDto(value, " Katter ", "Cats")));
        assertThat(find(value)).isEqualTo(new TensionCategoryNameDto(value, "Katter", "Cats"));

        service.save(List.of(new TensionCategoryNameDto(value, "", null)));
        assertThat(find(value)).isEqualTo(new TensionCategoryNameDto(value, value, value));
    }
}
