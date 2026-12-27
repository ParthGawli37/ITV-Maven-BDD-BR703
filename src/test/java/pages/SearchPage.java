package pages;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import base.BaseClass;
import utils.LoggerUtils;

public class SearchPage extends BaseClass {

    private static final By RESULTS = By.cssSelector("#search-results-panel a[data-search-nav-item][href*='/movies/']");

    @FindBy(css = "button[aria-haspopup='listbox']")
    private WebElement filterButton;

    @FindBy(xpath = "//*[@aria-label='Select tab']//*[@role='option'][contains(normalize-space(),'Movies')]")
    private WebElement moviesOption;

    @FindBy(css = "input[placeholder*='Search for events']")
    private WebElement searchInput;

    public SearchPage() {
        PageFactory.initElements(driver, this);
    }

    public void showOnlyMovies() {
        elementClick(filterButton);
        elementClick(moviesOption);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.textToBePresentInElement(filterButton, "Movies"));
        LoggerUtils.info("Selected Movies in the search");
    }

    public void enterTextToSearch(String text) {
        enterText(searchInput, text);
        LoggerUtils.info("Entered " + text + " in the search box");
    }

    /** Opens the result with exactly this title. */
    public void openMovie(String title) {
        WebElement result = new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> d.findElements(RESULTS).stream()
                .filter(link -> link.findElement(By.tagName("h5")).getText().trim().equalsIgnoreCase(title))
                .findFirst().orElse(null));
        elementClick(result);
        LoggerUtils.info("Opened " + title + " from the search results");
    }

    public void assertMoviePageOpen(String title) {
        By heading = By.xpath("//h1[contains(normalize-space(),\"" + title.replace("\"", "") + "\")]");
        WebElement opened = new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.visibilityOfElementLocated(heading));
        String url = driver.getCurrentUrl().toLowerCase(Locale.ROOT);
        Assert.assertTrue(opened.isDisplayed() && url.contains("/movies/"), "Not on a movie page: " + url);
        LoggerUtils.info("Movie page is open: " + url);
    }
}
