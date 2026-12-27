package pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import base.BaseClass;
import utils.LoggerUtils;

/**
 * District.in movie booking flow.
 *
 * Movie, theatre, date, showtime and seat data are discovered at runtime so
 * the test does not depend on a stale movie title or a guessed movie URL.
 */
public class MovieBookingPage extends BaseClass {

    private static final Pattern DATE_TEXT = Pattern.compile(
            "(?i)(\\d{1,2}\\s*(mon|tue|wed|thu|fri|sat|sun)|(mon|tue|wed|thu|fri|sat|sun)\\D*\\d{1,2})\\b.*");
    private static final Pattern TIME_TEXT = Pattern.compile(
            "(?i)\\d{1,2}:\\d{2}\\s*(am|pm)\\b.*");
    private static final Pattern UNAVAILABLE = Pattern.compile(
            "(?i).*(unavailable|occupied|booked|blocked|disabled|sold|not.?available).*");
    private static final int CLICK_RETRIES = 2;

    private String selectedTheatre;
    private String selectedDate;
    private String selectedShowtime;
    private WebElement selectedShowtimeElement;

    public MovieBookingPage() {
        super();
    }

    private By currentMovieLinks() {
        return By.cssSelector("a[href*='-movie-tickets-in-']");
    }

    private List<WebElement> currentMovieElements() {
        Map<String, WebElement> uniqueMovies = new LinkedHashMap<>();
        for (WebElement link : driver.findElements(currentMovieLinks())) {
            if (!isUsable(link)) continue;

            String href = cleanText(link.getAttribute("href"));
            String text = cleanText(link.getText());
            String key = !href.isBlank() ? href : text;

            if (!key.isBlank() && !text.isBlank()) {
                uniqueMovies.putIfAbsent(key, link);
            }
        }
        return new ArrayList<>(uniqueMovies.values());
    }

    private List<WebElement> waitForCurrentMovies(int minimum) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        return wait.until(d -> {
            List<WebElement> movies = currentMovieElements();
            return movies.size() >= minimum ? movies : null;
        });
    }

    public void assertCurrentMoviesAvailable() {
        List<WebElement> movies = waitForCurrentMovies(3);
        Assert.assertTrue(movies.size() >= 3,
                "Expected at least 3 current movies, but found " + movies.size());
        LoggerUtils.info("Current movie cards detected: " + movies.size());
        for (int i = 0; i < Math.min(movies.size(), 10); i++) {
            LoggerUtils.info("Current movie " + (i + 1) + ": " + cleanText(movies.get(i).getText()));
        }
    }

    /** The title of the first listed movie. Its card also shows a rating and languages on other lines. */
    public String getFirstMovie() {
        String title = waitForCurrentMovies(1).get(0).getText().strip().lines().findFirst().orElse("").strip();
        Assert.assertFalse(title.isBlank(), "The first movie has no title");
        LoggerUtils.info("First listed movie: " + title);
        return title;
    }

    /** Search opens a page about the movie. Its Book Tickets button opens the dates and showtimes. */
    public void openShowtimes() {
        elementClick(new WebDriverWait(driver, Duration.ofSeconds(20)).until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[self::button or self::a or @role='button'][normalize-space()='Book Tickets']"))));
        LoggerUtils.info("Opened the showtimes");
    }

    public void selectFirstAvailableDate() {
        List<WebElement> dateElements = new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> {
            List<WebElement> found = findDates();
            return found.isEmpty() ? null : found;
        });

        Assert.assertFalse(dateElements.isEmpty(), "No selectable movie dates were found");
        WebElement date = dateElements.get(0);
        selectedDate = cleanText(date.getText());
        clickSafely(date);
        waitForShowtimes();
        LoggerUtils.info("Selected date: " + selectedDate);
    }

    public void selectFirstTheatreWithAvailableShowtime() {
        selectedShowtimeElement = waitForShowtimes();
        selectedTheatre = inferTheatreName(selectedShowtimeElement);
        LoggerUtils.info("Selected theatre candidate: " + selectedTheatre);
    }

    public void selectFirstAvailableShowtime() {
        if (selectedShowtimeElement == null || !isUsable(selectedShowtimeElement)) {
            selectFirstTheatreWithAvailableShowtime();
        }

        selectedShowtime = cleanText(selectedShowtimeElement.getText());
        clickSafely(selectedShowtimeElement);
        waitForSeatMap();
        LoggerUtils.info("Selected showtime: " + selectedShowtime + " at " + selectedTheatre);
    }

    public void assertAtLeastTwoSeatsAvailable() {
        List<WebElement> seats = findAvailableSeats();
        Assert.assertTrue(seats.size() >= 2,
                "Expected at least 2 available seats, but found " + seats.size());
        LoggerUtils.info("Available seats detected: " + seats.size());
    }

    /**
     * Picks a pair of adjacent available seats closest to the visual centre of
     * the seat map. This is a heuristic, not a claim that District marks a
     * particular seat as objectively 'best'.
     */
    public void selectBestAdjacentSeatsForTwo() {
        List<WebElement> seats = findAvailableSeats();
        Assert.assertTrue(seats.size() >= 2,
                "Cannot select 2 seats because fewer than 2 available seats were detected");

        List<WebElement> bestPair = findBestAdjacentPair(seats);
        Assert.assertEquals(bestPair.size(), 2,
                "Could not find a pair of adjacent available seats");

        for (WebElement seat : bestPair) {
            clickSafely(seat);
        }
        LoggerUtils.info("Selected best adjacent seats for 2 people");
    }

    public void clickProceedOrCheckIn() {
        By proceed = By.xpath(
                "//*[self::button or @role='button' or self::a]"
                + "[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'proceed')"
                + " or contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'check in')]");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        WebElement button = wait.until(d -> {
            for (WebElement element : d.findElements(proceed)) {
                if (isUsable(element)) return element;
            }
            return null;
        });

        clickSafely(button);
        waitForPageLoad();
        LoggerUtils.info("Clicked Proceed/Check In button");
    }

    public void assertBookingFlowContinued() {
        String url = driver.getCurrentUrl().toLowerCase(Locale.ROOT);
        String pageText = cleanText(driver.findElement(By.tagName("body")).getText()).toLowerCase(Locale.ROOT);

        boolean progressed = url.contains("checkout")
                || url.contains("booking")
                || url.contains("payment")
                || pageText.contains("checkout")
                || pageText.contains("payment")
                || pageText.contains("contact details")
                || pageText.contains("review booking")
                || pageText.contains("confirm");

        Assert.assertTrue(progressed,
                "Proceed/Check In was clicked, but the next booking step could not be detected. URL=" + url);
    }

    private List<WebElement> findDates() {
        return driver.findElements(By.xpath("//*[self::button or @role='button' or self::a]")).stream()
                .filter(element -> isUsable(element) && DATE_TEXT.matcher(cleanText(element.getText())).matches())
                .toList();
    }

    /** A stream, so that looking for the first showtime does not check the hundreds after it. */
    private Stream<WebElement> availableShowtimes() {
        return driver.findElements(By.xpath("//*[self::button or @role='button' or self::a or self::li]"
                + "[contains(.,' AM') or contains(.,' PM')]")).stream().filter(element -> {
                    String text = cleanText(element.getText());
                    return TIME_TEXT.matcher(text).matches() && !UNAVAILABLE.matcher(text).matches() && isUsable(element);
                });
    }

    private List<WebElement> findAvailableSeats() {
        List<WebElement> candidates = driver.findElements(By.cssSelector(
                "[data-testid*='seat'], [data-seat], [data-seat-status], "
                + "[aria-label*='seat' i], [aria-label*='available' i], [class*='seat']"));
        List<WebElement> result = new ArrayList<>();

        for (WebElement seat : candidates) {
            if (!isUsable(seat)) continue;

            String metadata = (cleanText(seat.getAttribute("aria-label")) + " "
                    + cleanText(seat.getAttribute("class")) + " "
                    + cleanText(seat.getAttribute("data-seat-status"))).toLowerCase(Locale.ROOT);

            if (UNAVAILABLE.matcher(metadata).matches()) continue;

            String tag = seat.getTagName().toLowerCase(Locale.ROOT);
            if ("svg".equals(tag) || "path".equals(tag)) continue;

            if (seat.getRect().getWidth() < 5 || seat.getRect().getHeight() < 5) continue;
            result.add(seat);
        }
        return result;
    }

    private List<WebElement> findBestAdjacentPair(List<WebElement> seats) {
        List<WebElement> best = new ArrayList<>();
        double viewportCenterX = driver.manage().window().getSize().getWidth() / 2.0;
        double viewportCenterY = driver.manage().window().getSize().getHeight() / 2.0;
        double bestScore = Double.MAX_VALUE;

        Map<WebElement, Rectangle> places = new LinkedHashMap<>();
        for (WebElement seat : seats) {
            places.put(seat, seat.getRect());
        }

        for (WebElement first : seats) {
            for (WebElement second : seats) {
                if (first.equals(second)) continue;

                double yGap = Math.abs(places.get(first).getY() - places.get(second).getY());
                double firstRight = places.get(first).getX() + places.get(first).getWidth();
                double secondLeft = places.get(second).getX();
                double gap = Math.abs(secondLeft - firstRight);

                if (yGap > 15 || gap > 80) continue;

                double pairCenterX = (places.get(first).getX() + places.get(second).getX()) / 2.0;
                double pairCenterY = (places.get(first).getY() + places.get(second).getY()) / 2.0;
                double score = (gap * 4)
                        + Math.abs(pairCenterX - viewportCenterX)
                        + Math.abs(pairCenterY - viewportCenterY) * 0.25;

                if (score < bestScore) {
                    bestScore = score;
                    best = List.of(first, second);
                }
            }
        }
        return best;
    }

    private String inferTheatreName(WebElement showtime) {
        // Each theatre name is a link above its list of showtimes.
        List<WebElement> names = showtime.findElements(By.xpath("preceding::a[normalize-space()][1]"));
        return names.isEmpty() ? "First available theatre" : cleanText(names.get(0).getText());
    }

    private WebElement waitForShowtimes() {
        return new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(d -> availableShowtimes().findFirst().orElse(null));
    }

    private void waitForSeatMap() {
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(d -> !findAvailableSeats().isEmpty());
    }

    private boolean isUsable(WebElement element) {
        try {
            return element.isDisplayed() && element.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    /** Retries a click only for transient Selenium interaction failures. */
    private void clickSafely(WebElement element) {
        RuntimeException lastFailure = null;

        for (int attempt = 1; attempt <= CLICK_RETRIES; attempt++) {
            try {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block:'center',inline:'center'});", element);
                try {
                    element.click();
                } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
                    lastFailure = e;
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
                }
                return;
            } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                lastFailure = e;
                pause(300L * attempt);
            }
        }
        throw lastFailure;
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Click retry wait was interrupted", e);
        }
    }

    private String cleanText(String value) {
        return value == null ? "" : value.replaceAll("\\s+", " ").trim();
    }
}
