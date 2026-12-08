package controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;


/**
 * The FetchFromAlphaVantage class implements the FetchFromAPI interface and provides methods for
 * fetching data from the Alpha Vantage API.
 */
class FetchFromAlphaVantage implements FetchFromAPI {

  /**
   * The API key used for accessing the stock data service.
   */
  private final String apiKey;

  /**
   * Name of the environment variable that holds the Alpha Vantage API key.
   */
  static final String API_KEY_ENV_VAR = "ALPHA_VANTAGE_API_KEY";

  /**
   * Constructs a FetchFromAlphaVantage object that reads its API key from the
   * ALPHA_VANTAGE_API_KEY environment variable, so no secret is stored in the code.
   */
  FetchFromAlphaVantage() {
    this(System.getenv(API_KEY_ENV_VAR));
  }

  /**
   * Constructs a FetchFromAlphaVantage object with a custom API key.
   *
   * @param apiKey The API key for accessing the stock data service.
   */
  FetchFromAlphaVantage(String apiKey) {
    this.apiKey = apiKey;
  }

  @Override
  public StringBuilder fetchData(String ticker) {
    if (apiKey == null || apiKey.isBlank()) {
      throw new IllegalStateException("No Alpha Vantage API key found. Set the "
              + API_KEY_ENV_VAR + " environment variable (get a free key at "
              + "https://www.alphavantage.co/support/#api-key).");
    }
    URL url;

    try {
      url = new URL("https://www.alphavantage"
              + ".co/query?function=TIME_SERIES_DAILY"
              + "&outputsize=full"
              + "&symbol"
              + "=" + ticker + "&apikey=" + apiKey + "&datatype=csv");
    } catch (MalformedURLException e) {
      throw new RuntimeException("the alphavantage API has either changed or "
              + "no longer works");
    }

    InputStream in;
    StringBuilder output = new StringBuilder();

    try {
      in = url.openStream();
      int b;

      while ((b = in.read()) != -1) {
        output.append((char) b);
      }
    } catch (IOException e) {
      throw new RuntimeException("No price data found for " + ticker);
    }
    if (output.length() == 0 || output.charAt(0) == '{') {
      // Alpha Vantage answers with a JSON message instead of CSV when the key is
      // invalid or the free-tier rate limit has been reached.
      throw new RuntimeException("Alpha Vantage returned no price data for " + ticker
              + " (check the API key or try again later; the free tier is rate limited).");
    }
    return output;
  }

}
