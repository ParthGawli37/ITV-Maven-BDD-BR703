package stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.HomePage;
import pages.MovieBookingPage;
import pages.SearchPage;

public class DistrictSteps {

    private final HomePage homePage = new HomePage();
    private final SearchPage searchPage = new SearchPage();
    private final MovieBookingPage bookingPage = new MovieBookingPage();

    private String movie;

    @Given("I am on the District.in home page")
    public void open_home_page() {
        homePage.openHomePage();
    }

    @Given("Mumbai is the selected District location")
    public void select_mumbai_location() {
        homePage.selectLocation("Mumbai");
    }

    @When("I open the Movies section")
    public void open_movies_section() {
        homePage.openMoviesSection();
    }

    @When("I search for the first listed movie")
    public void search_for_first_movie() {
        movie = bookingPage.getFirstMovie();
        homePage.openSearch();
        searchPage.showOnlyMovies();
        searchPage.enterTextToSearch(movie);
    }

    @When("I open that movie from the search results")
    public void open_movie_from_search() {
        searchPage.openMovie(movie);
        searchPage.assertMoviePageOpen(movie);
    }

    @When("I open the showtimes of that movie")
    public void open_showtimes() {
        bookingPage.openShowtimes();
    }

    @Then("the page of that movie should be open")
    public void verify_movie_page() {
        searchPage.assertMoviePageOpen(movie);
    }

    @Then("at least 3 current movies should be listed")
    public void verify_current_movies() {
        bookingPage.assertCurrentMoviesAvailable();
    }

    @Then("a theatre with an available showtime should be listed")
    @When("I select the first theatre with an available showtime")
    public void select_first_theatre() {
        bookingPage.selectFirstTheatreWithAvailableShowtime();
    }

    @When("I select the first available date")
    public void select_first_available_date() {
        bookingPage.selectFirstAvailableDate();
    }

    @When("I select that showtime")
    public void select_showtime() {
        bookingPage.selectFirstAvailableShowtime();
    }

    @Then("at least 2 seats should be available")
    public void verify_two_seats_available() {
        bookingPage.assertAtLeastTwoSeatsAvailable();
    }

    @When("I select the best adjacent seats for 2 people")
    public void select_best_seats() {
        bookingPage.selectBestAdjacentSeatsForTwo();
    }

    @When("I click the Proceed or Check In button")
    public void click_proceed_or_check_in() {
        bookingPage.clickProceedOrCheckIn();
    }

    @Then("the booking flow should continue to the next step")
    public void verify_booking_flow_continued() {
        bookingPage.assertBookingFlowContinued();
    }
}
