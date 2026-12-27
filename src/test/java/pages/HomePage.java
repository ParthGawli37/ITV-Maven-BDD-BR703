package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import base.BaseClass;
import utils.ConfigReader;
import utils.LoggerUtils;

public class HomePage extends BaseClass {

    @FindBy(css = "header button")
    private WebElement locationButton;

    @FindBy(css = "[role='dialog'] input[placeholder*='Search city']")
    private WebElement citySearch;

    @FindBy(css = "[aria-label='Open search']")
    private WebElement searchButton;

    public HomePage() {
        PageFactory.initElements(driver, this);
    }

    public void openHomePage() {
        String url = ConfigReader.getHomeUrl();
        driver.get(url);
        waitForPageLoad();
        LoggerUtils.info("Opened the home page: " + url);
    }

    public void selectLocation(String city) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        elementClick(locationButton);
        enterText(citySearch, city);
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//*[@role='dialog']//button[.//span[normalize-space()='" + city + "']]"))).click();
        wait.until(ExpectedConditions.textToBePresentInElement(locationButton, city));
        LoggerUtils.info("Location set to " + city);
    }

    public void openMoviesSection() {
        String url = ConfigReader.getMoviesUrl();
        driver.get(url);
        waitForPageLoad();
        LoggerUtils.info("Opened the current movies: " + url);
    }

    public void openSearch() {
        elementClick(searchButton);
        LoggerUtils.info("Opened the search");
    }
}
