package com.quizapp.service;

import com.quizapp.dto.AccountExportDto;
import com.quizapp.dto.AuthResponse;
import com.quizapp.security.JwtService;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.AdventDay;
import com.quizapp.model.AdventEntry;
import com.quizapp.model.AppUser;
import com.quizapp.model.Report;
import com.quizapp.model.SubmittedQuestion;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.DailyQuizAnswerRepository;
import com.quizapp.repository.DailyQuizAttemptRepository;
import com.quizapp.repository.AdventDayRepository;
import com.quizapp.repository.DailyQuizComplaintRepository;
import com.quizapp.repository.AdventEntryRepository;
import com.quizapp.repository.AdventProfileRepository;
import com.quizapp.repository.DailyQuizResultRepository;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.LineupAttemptRepository;
import com.quizapp.repository.ReportRepository;
import com.quizapp.repository.SavedQuizRepository;
import com.quizapp.repository.SubmittedQuestionRepository;
import com.quizapp.security.LoginRateLimiter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Self-service GDPR rights - "download my data" and "delete my account". See
// the plan doc for why submitted questions/reports are anonymized rather than
// deleted outright (they're shared content other people already see/reviewed)
// while saved quizzes and play history, which are genuinely personal, are
// deleted along with the account itself.
@Service
public class AccountService {

    private final AppUserRepository appUserRepository;
    private final SavedQuizRepository savedQuizRepository;
    private final SubmittedQuestionRepository submittedQuestionRepository;
    private final ReportRepository reportRepository;
    private final GridAttemptRepository gridAttemptRepository;
    private final LineupAttemptRepository lineupAttemptRepository;
    private final DailyQuizAttemptRepository dailyQuizAttemptRepository;
    private final DailyQuizAnswerRepository dailyQuizAnswerRepository;
    private final DailyQuizResultRepository dailyQuizResultRepository;
    private final AdventDayRepository adventDayRepository;
    private final DailyQuizComplaintRepository dailyQuizComplaintRepository;
    private final AdventEntryRepository adventEntryRepository;
    private final AdventProfileRepository adventProfileRepository;
    private final com.quizapp.repository.AdventComplaintRepository adventComplaintRepository;
    private final com.quizapp.repository.AdventChangeRequestRepository adventChangeRequestRepository;
    private final com.quizapp.repository.PartyBoardRepository partyBoardRepository;
    private final PartyBoardImageService partyBoardImageService;
    private final PasswordEncoder passwordEncoder;
    private final LoginRateLimiter loginRateLimiter;
    private final JwtService jwtService;
    private final LeagueService leagueService;
    private final DisplayNameService displayNameService;
    private final com.quizapp.security.TokenVersions tokenVersions;
    private final com.quizapp.repository.PushDeviceRepository pushDeviceRepository;
    private final com.quizapp.service.apple.AppleSignInClient appleSignInClient;

    public AccountService(AppUserRepository appUserRepository,
                           SavedQuizRepository savedQuizRepository,
                           SubmittedQuestionRepository submittedQuestionRepository,
                           ReportRepository reportRepository,
                           GridAttemptRepository gridAttemptRepository,
                           LineupAttemptRepository lineupAttemptRepository,
                           DailyQuizAttemptRepository dailyQuizAttemptRepository,
                           DailyQuizAnswerRepository dailyQuizAnswerRepository,
                           DailyQuizResultRepository dailyQuizResultRepository,
                           AdventDayRepository adventDayRepository,
                           DailyQuizComplaintRepository dailyQuizComplaintRepository,
                           AdventEntryRepository adventEntryRepository,
                           AdventProfileRepository adventProfileRepository,
                           com.quizapp.repository.AdventComplaintRepository adventComplaintRepository,
                           com.quizapp.repository.AdventChangeRequestRepository adventChangeRequestRepository,
                           com.quizapp.repository.PartyBoardRepository partyBoardRepository,
                           PartyBoardImageService partyBoardImageService,
                           PasswordEncoder passwordEncoder,
                           LoginRateLimiter loginRateLimiter,
                           JwtService jwtService,
                           LeagueService leagueService,
                          DisplayNameService displayNameService,
                          com.quizapp.security.TokenVersions tokenVersions,
                          com.quizapp.repository.PushDeviceRepository pushDeviceRepository,
                          com.quizapp.service.apple.AppleSignInClient appleSignInClient) {
        this.pushDeviceRepository = pushDeviceRepository;
        this.appleSignInClient = appleSignInClient;
        this.jwtService = jwtService;
        this.leagueService = leagueService;
        this.displayNameService = displayNameService;
        this.tokenVersions = tokenVersions;
        this.appUserRepository = appUserRepository;
        this.savedQuizRepository = savedQuizRepository;
        this.submittedQuestionRepository = submittedQuestionRepository;
        this.reportRepository = reportRepository;
        this.gridAttemptRepository = gridAttemptRepository;
        this.lineupAttemptRepository = lineupAttemptRepository;
        this.dailyQuizAttemptRepository = dailyQuizAttemptRepository;
        this.dailyQuizAnswerRepository = dailyQuizAnswerRepository;
        this.dailyQuizResultRepository = dailyQuizResultRepository;
        this.adventDayRepository = adventDayRepository;
        this.dailyQuizComplaintRepository = dailyQuizComplaintRepository;
        this.adventEntryRepository = adventEntryRepository;
        this.adventProfileRepository = adventProfileRepository;
        this.adventComplaintRepository = adventComplaintRepository;
        this.adventChangeRequestRepository = adventChangeRequestRepository;
        this.partyBoardRepository = partyBoardRepository;
        this.partyBoardImageService = partyBoardImageService;
        this.passwordEncoder = passwordEncoder;
        this.loginRateLimiter = loginRateLimiter;
    }

    static final int MIN_PASSWORD_LENGTH = 8; // same as registering and resetting
    static final int MAX_PASSWORD_LENGTH = 72; // what bcrypt can use - anything longer would be silently cut off

    /** Every place a password is chosen (sign-up, reset, change) refuses one bcrypt would quietly cut short. */
    static void requirePasswordFits(String password) {
        if (password != null && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Passordet kan høyst være " + MAX_PASSWORD_LENGTH + " tegn.");
        }
    }

    /** Whether this account has a password at all - an account that only ever signed in with Google doesn't. */
    @Transactional(readOnly = true)
    public boolean hasPassword(String email) {
        return requireUser(email).getPasswordHash() != null;
    }

    /**
     * Lets a signed-in user choose a new password. The current one must be given, so someone who finds a
     * phone left logged in can't lock the owner out; wrong guesses count against the same limit as logging in.
     * Returns a fresh sign-in: a new password withdraws every sign-in issued before it (another device, or a
     * stolen token) - this one included, so the caller swaps in the new token to stay signed in here.
     */
    @Transactional
    public AuthResponse changePassword(String email, String currentPassword, String newPassword) {
        String limitKey = "change-password:" + email;
        loginRateLimiter.checkAllowed(limitKey);
        AppUser user = requireUser(email);
        if (user.getPasswordHash() == null) {
            if (user.getGoogleSubject() == null && user.getAppleSubject() != null) {
                throw new IllegalArgumentException("Kontoen din bruker Apple-innlogging og har ikke noe passord å endre.");
            }
            throw new IllegalArgumentException("Kontoen din bruker Google-innlogging og har ikke noe passord å endre.");
        }
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            loginRateLimiter.recordFailure(limitKey);
            throw new IllegalArgumentException("Feil nåværende passord.");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Passordet må være minst " + MIN_PASSWORD_LENGTH + " tegn.");
        }
        requirePasswordFits(newPassword);
        if (newPassword.equals(currentPassword)) {
            throw new IllegalArgumentException("Det nye passordet må være forskjellig fra det gamle.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        // A reset link that was requested earlier shouldn't keep working now that the password was just chosen.
        user.setResetTokenHash(null);
        user.setResetTokenExpiresAt(null);
        tokenVersions.bump(user);
        appUserRepository.save(user);
        loginRateLimiter.recordSuccess(limitKey);
        String token = jwtService.generateToken(user.getEmail(), "USER", user.getId(), user.getName());
        return new AuthResponse(token, user.getName(), "USER");
    }

    static final int MIN_NAME_LENGTH = 2;
    static final int MAX_NAME_LENGTH = 40;

    /** Tidies a typed display name: trims, collapses runs of whitespace, rejects empty/too long/odd characters. */
    static String cleanDisplayName(String raw) {
        String name = raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
        if (name.length() < MIN_NAME_LENGTH) {
            throw new IllegalArgumentException("Navnet ditt må ha minst " + MIN_NAME_LENGTH + " tegn.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Navnet ditt kan ha høyst " + MAX_NAME_LENGTH + " tegn.");
        }
        if (name.chars().anyMatch(c -> Character.isISOControl(c) || c == '<' || c == '>')) {
            throw new IllegalArgumentException("Navnet ditt kan ikke inneholde disse tegnene.");
        }
        return name;
    }

    /**
     * Lets a player choose the name the app shows for them (leaderboards, weekly standings, game rooms).
     * Returns a fresh sign-in token carrying the new name, so the current session shows it straight away.
     * Names are unique ignoring case (see DisplayNameService); keeping your own name, or changing only its
     * capitalisation, is fine.
     */
    @Transactional
    public AuthResponse updateDisplayName(String email, String rawName) {
        AppUser user = requireUser(email);
        String name = cleanDisplayName(rawName);
        displayNameService.requireFree(name, user.getId());
        user.setName(name);
        appUserRepository.save(user);
        dailyQuizResultRepository.updatePlayerName(user.getId(), name); // the retained daily quiz results use it too
        String token = jwtService.generateToken(user.getEmail(), "USER", user.getId(), name);
        return new AuthResponse(token, name, "USER");
    }

    @Transactional(readOnly = true)
    public AccountExportDto exportData(String email) {
        AppUser user = requireUser(email);

        AccountExportDto dto = new AccountExportDto();
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setGoogleLinked(user.getGoogleSubject() != null);
        dto.setAppleLinked(user.getAppleSubject() != null);
        dto.setCreatedAt(user.getCreatedAt());

        dto.setSavedQuizzes(savedQuizRepository.findByOwner_EmailOrderByCreatedAtDesc(email).stream()
                .map(q -> new AccountExportDto.SavedQuizExport(q.getTitle(), q.getLanguage().name(), q.getCreatedAt()))
                .collect(Collectors.toList()));

        dto.setSubmittedQuestions(submittedQuestionRepository.findBySubmittedBy_EmailOrderByCreatedAtDesc(email).stream()
                .map(q -> new AccountExportDto.SubmittedQuestionExport(
                        q.getQuestionText(), q.getAnswer(), q.getCategory(), q.getStatus().name(), q.getCreatedAt()))
                .collect(Collectors.toList()));

        dto.setReports(reportRepository.findByReportedBy_EmailOrderByCreatedAtDesc(email).stream()
                .map(r -> new AccountExportDto.ReportExport(r.getArea(), r.getMessage(), r.getStatus().name(), r.getCreatedAt()))
                .collect(Collectors.toList()));

        dto.setGridAttempts(gridAttemptRepository.findByUser_Email(email).stream()
                .map(a -> new AccountExportDto.GridAttemptExport(a.getGrid().getTitle(), a.isCompleted(), a.getStrikesUsed()))
                .collect(Collectors.toList()));

        dto.setLineupAttempts(lineupAttemptRepository.findByUser_Email(email).stream()
                .map(a -> new AccountExportDto.LineupAttemptExport(a.getLineup().getTitle(), a.isCompleted(), a.getStrikesUsed()))
                .collect(Collectors.toList()));

        dto.setDailyQuizAttempts(dailyQuizAttemptRepository.findByUser_Email(email).stream()
                .map(a -> new AccountExportDto.DailyQuizAttemptExport(a.getSet().getQuizDate(), a.getStatus().name(), a.getScore()))
                .collect(Collectors.toList()));

        Map<Long, AdventDay> adventDays = adventDayRepository.findAllById(adventEntryRepository.findByUserId(user.getId()).stream()
                .map(AdventEntry::getDayId).collect(Collectors.toSet())).stream().collect(Collectors.toMap(AdventDay::getId, d -> d));
        dto.setAdventEntries(adventEntryRepository.findByUserId(user.getId()).stream()
                .filter(e -> adventDays.containsKey(e.getDayId()))
                .map(e -> new AccountExportDto.AdventEntryExport(adventDays.get(e.getDayId()).getSeasonYear(),
                        adventDays.get(e.getDayId()).getDayNumber(), e.getAnswers(), e.isRisky(), e.isJokerUsed()))
                .collect(Collectors.toList()));

        // The compact per-day results behind the weekly standings - kept for weeks after the quiz
        // itself (and its attempt, above) has been deleted, so they're part of "everything tied to you".
        dto.setDailyQuizResults(dailyQuizResultRepository.findByUserIdOrderByQuizDateDesc(user.getId()).stream()
                .map(r -> new AccountExportDto.DailyQuizResultExport(r.getQuizDate(), r.getScore(), r.getMaxScore(), r.isIncludeOnLeaderboard()))
                .collect(Collectors.toList()));

        return dto;
    }

    @Transactional
    public void deleteAccount(String email, String password) {
        AppUser user = requireUser(email);

        if (user.getPasswordHash() != null) {
            if (password == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
                throw new IllegalArgumentException("Feil passord.");
            }
        }

        // Anonymize contributions to shared content instead of deleting it -
        // other people may already be seeing/reviewing this.
        List<SubmittedQuestion> submitted = submittedQuestionRepository
                .findBySubmittedBy_EmailOrderByCreatedAtDesc(email);
        submitted.forEach(q -> q.setSubmittedBy(null));
        submittedQuestionRepository.saveAll(submitted);

        List<Report> reports = reportRepository.findByReportedBy_EmailOrderByCreatedAtDesc(email);
        reports.forEach(r -> r.setReportedBy(null));
        reportRepository.saveAll(reports);

        // Delete genuinely personal data outright.
        savedQuizRepository.deleteAll(savedQuizRepository.findByOwner_EmailOrderByCreatedAtDesc(email));
        gridAttemptRepository.deleteAll(gridAttemptRepository.findByUser_Email(email));
        lineupAttemptRepository.deleteAll(lineupAttemptRepository.findByUser_Email(email));
        // Answers reference their attempt with a non-nullable FK - must go first.
        dailyQuizAttemptRepository.findByUser_Email(email).forEach(a -> {
            dailyQuizComplaintRepository.deleteByAnswer_Attempt_Id(a.getId()); // complaints reference the answers
            dailyQuizAnswerRepository.deleteByAttempt_Id(a.getId());
        });
        dailyQuizAttemptRepository.deleteAll(dailyQuizAttemptRepository.findByUser_Email(email));
        // Keyed by user id with no foreign key (see DailyQuizResult), so nothing cleans these up for us.
        dailyQuizResultRepository.deleteByUserId(user.getId());
        // Same for the advent calendar: entries and the one setting are keyed by user id only.
        adventEntryRepository.deleteByUserId(user.getId());
        adventComplaintRepository.deleteByUserId(user.getId());
        adventChangeRequestRepository.deleteByUserId(user.getId());
        adventProfileRepository.deleteById(user.getId());
        // their own category boards, and the pictures uploaded for them
        partyBoardImageService.deleteAllOf(user.getId());
        partyBoardRepository.deleteByOwnerUserId(user.getId());
        // Leagues: out of every league (one they ran passes to the next member), and their league scores go too
        leagueService.removeUser(user.getId());
        // the phones that got their push notifications
        pushDeviceRepository.deleteByUserId(user.getId());

        // Apple requires that deleting the account also withdraws the app's access to the Apple ID
        if (user.getAppleRefreshToken() != null) appleSignInClient.revoke(user.getAppleRefreshToken());
        appUserRepository.delete(user);
        tokenVersions.forget(user.getId()); // its sign-ins stop working at once (there's no version left to match)
    }

    private AppUser requireUser(String email) {
        return appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Fant ikke konto for " + email));
    }
}
