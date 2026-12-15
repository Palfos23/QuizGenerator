package com.quizapp.service;

import com.quizapp.dto.ImportResultDto;
import com.quizapp.model.Language;
import com.quizapp.model.Question;
import com.quizapp.repository.QuestionRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PushbackInputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Expects a CSV with a header row containing (case-insensitive, any order):
 * question, category, difficulty, language, answer, and optionally couldChange and alternatives (other answers the
 * daily quiz accepts, separated by "|").
 *
 * Example:
 *   question,category,difficulty,language,answer,couldChange,alternatives
 *   "What is the capital of Italy?",Geography,2,EN,Rome,false,Roma
 */
@Service
public class QuestionImportService {

    private static final Set<String> TRUE_VALUES = Set.of("true", "yes", "1", "y");
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private final QuestionRepository questionRepository;
    private final AnswerAlternativesService alternativesService;

    public QuestionImportService(QuestionRepository questionRepository, AnswerAlternativesService alternativesService) {
        this.questionRepository = questionRepository;
        this.alternativesService = alternativesService;
    }

    @Transactional
    public ImportResultDto importCsv(MultipartFile file) {
        ImportResultDto result = new ImportResultDto();
        List<Question> toSave = new ArrayList<>();
        List<List<String>> alternatives = new ArrayList<>();

        try (Reader reader = openStrippingBom(file)) {
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreHeaderCase(true)
                    .setTrim(true)
                    .build();

            try (CSVParser parser = new CSVParser(reader, format)) {
                for (CSVRecord record : parser) {
                    try {
                        Question question = parseRow(record);
                        List<String> alts = parseAlternatives(record);
                        toSave.add(question);
                        alternatives.add(alts);
                    } catch (RowValidationException e) {
                        result.setSkipped(result.getSkipped() + 1);
                        result.getErrors().add("Rad " + record.getRecordNumber() + ": " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Kunne ikke lese den opplastede filen: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            // malformed CSV structure itself (e.g. no header row) - not a per-row problem
            throw new IllegalArgumentException("Kunne ikke tolke CSV-filen: " + e.getMessage());
        }

        List<Question> saved = questionRepository.saveAll(toSave);
        for (int i = 0; i < saved.size(); i++) {
            if (!alternatives.get(i).isEmpty()) alternativesService.save(saved.get(i).getId(), alternatives.get(i));
        }
        result.setImported(toSave.size());
        return result;
    }

    /**
     * Excel and Google Sheets' "CSV UTF-8" export prepends a byte-order-mark (EF BB BF).
     * Left in place, it silently attaches itself to the first header's name (turning
     * "question" into "\uFEFFquestion"), which made every row fail with a false
     * "question is required" error. Strip it here if present.
     */
    private Reader openStrippingBom(MultipartFile file) throws IOException {
        PushbackInputStream pushback = new PushbackInputStream(
                new BufferedInputStream(file.getInputStream()), UTF8_BOM.length);

        byte[] maybeBom = new byte[UTF8_BOM.length];
        int read = pushback.read(maybeBom, 0, UTF8_BOM.length);

        if (read < UTF8_BOM.length || !java.util.Arrays.equals(maybeBom, UTF8_BOM)) {
            // not a BOM (or a short file) - put back whatever we peeked at
            if (read > 0) {
                pushback.unread(maybeBom, 0, read);
            }
        }

        return new InputStreamReader(pushback, StandardCharsets.UTF_8);
    }

    private Question parseRow(CSVRecord record) {
        String questionText = safeGet(record, "question");
        String category = safeGet(record, "category");
        String difficultyRaw = safeGet(record, "difficulty");
        String languageRaw = safeGet(record, "language");
        String answer = safeGet(record, "answer");
        String couldChangeRaw = safeGet(record, "couldChange");

        if (isBlank(questionText)) throw new RowValidationException("\"question\" må fylles ut");
        if (isBlank(category)) throw new RowValidationException("\"category\" må fylles ut");
        if (isBlank(answer)) throw new RowValidationException("\"answer\" må fylles ut");
        if (isBlank(languageRaw)) throw new RowValidationException("\"language\" må fylles ut");
        if (isBlank(difficultyRaw)) throw new RowValidationException("\"difficulty\" må fylles ut");

        int difficulty;
        try {
            difficulty = Integer.parseInt(difficultyRaw.trim());
        } catch (NumberFormatException e) {
            throw new RowValidationException("\"difficulty\" må være et heltall, fikk \"" + difficultyRaw + "\"");
        }
        if (difficulty < 1 || difficulty > 10) {
            throw new RowValidationException("\"difficulty\" må være mellom 1 og 10, fikk " + difficulty);
        }

        Language language;
        try {
            language = Language.valueOf(languageRaw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RowValidationException("\"language\" må være en av EN, DE, FR, ES, NO - fikk \"" + languageRaw + "\"");
        }

        boolean couldChange = couldChangeRaw != null && TRUE_VALUES.contains(couldChangeRaw.trim().toLowerCase());

        Question question = new Question();
        question.setQuestionText(questionText.trim());
        question.setCategory(category.trim());
        question.setDifficultyLevel(difficulty);
        question.setLanguage(language);
        question.setAnswer(answer.trim());
        question.setCouldChange(couldChange);
        return question;
    }

    /** The optional "alternatives" column: answers separated by "|", checked here so a too-long one only skips its row. */
    private List<String> parseAlternatives(CSVRecord record) {
        String raw = safeGet(record, "alternatives");
        if (isBlank(raw)) return List.of();
        List<String> alts = java.util.Arrays.stream(raw.split("\\|")).map(String::trim).filter(a -> !a.isEmpty()).toList();
        try {
            AnswerAlternativesService.keys(alts);
        } catch (IllegalArgumentException e) {
            throw new RowValidationException("\"alternatives\": " + e.getMessage());
        }
        return alts;
    }

    private String safeGet(CSVRecord record, String column) {
        return record.isMapped(column) ? record.get(column) : null;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static final class RowValidationException extends RuntimeException {
        RowValidationException(String message) {
            super(message);
        }
    }
}
