Feature: District.in movie booking
  Validate the user journey from location selection and search to movie booking.
  Every scenario uses a movie that is showing now, so it does not depend on one title.

  Background:
    Given I am on the District.in home page
    And Mumbai is the selected District location
    When I open the Movies section
    Then at least 3 current movies should be listed

  @SmokeTest
  Scenario: Search for a current movie in Mumbai
    When I search for the first listed movie
    And I open that movie from the search results
    Then the page of that movie should be open

  @SmokeTest
  Scenario: Find a showtime for a current movie
    When I search for the first listed movie
    And I open that movie from the search results
    And I open the showtimes of that movie
    And I select the first available date
    Then a theatre with an available showtime should be listed

  @RegressionTest
  Scenario: Book two seats for a current movie up to the proceed step
    When I search for the first listed movie
    And I open that movie from the search results
    And I open the showtimes of that movie
    And I select the first available date
    And I select the first theatre with an available showtime
    And I select that showtime
    Then at least 2 seats should be available
    When I select the best adjacent seats for 2 people
    And I click the Proceed or Check In button
    Then the booking flow should continue to the next step
