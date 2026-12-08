# Stock Portfolio Management System

A Java desktop application for creating and managing stock portfolios, with
historical price data, portfolio valuation, and investment analytics. Built
January–April 2024 as the Programming Design Paradigms (PDP) course project
at Northeastern University.

The app follows an MVC architecture and comes with two interfaces: a Swing
GUI (the default) and a text-based console mode. Prices are fetched from the
Alpha Vantage API and cached locally, so each ticker is downloaded at most
once per day.

## Features

**Portfolios**

- **Inflexible portfolios** — create a portfolio with a fixed set of stocks
  and quantities. Once created, its composition cannot be changed.
- **Flexible portfolios** — buy and sell shares on specific dates, and view
  the composition as of any date.
- **Cost basis** — compute the cost basis of a flexible portfolio for a
  given date.
- **Save / load** — persist portfolios to CSV files and load them back.

**Valuation and analytics**

- Portfolio value on any date, and composition at any date.
- Gain or loss for a stock on a date, or over a date range.
- X-day moving averages, crossover events (price vs. moving average), and
  moving crossovers (one moving average vs. another).
- Performance charts for a stock or a portfolio over a period, with an
  automatically determined scale.

**Investment strategies**

- **Dollar-cost averaging** — schedule recurring investments of a fixed
  amount at a regular interval (e.g. every 30 days), split across stocks
  by chosen weights. The strategy generates the buy transactions and can
  be applied to a flexible portfolio.

**Market data**

- Daily historical prices from the Alpha Vantage API
  (`TIME_SERIES_DAILY`, CSV format).
- Fetched data is cached under `Data/<today's date>/<TICKER>.csv`, so a
  ticker is only fetched from the API once per day; later lookups read the
  local cache.
- Ticker symbols and stock names are validated against `stocks.csv`.

## Tech Stack

- **Language:** Java
- **UI:** Java Swing (GUI) and a console interface; JDatePicker for the
  calendar-based date picker in the GUI
- **Testing:** JUnit 4
- **Market data:** Alpha Vantage API (daily time series, CSV format)

## Architecture

The project follows MVC, with the model, view, and controller in separate
packages, plus design patterns used where they fit the problem:

| Layer | Contents |
| --- | --- |
| Model (`src/model/`) | `InvestmentManager` / `InvestmentManagerImpl` (portfolio directory), `Portfolio`, `InflexiblePortfolioImpl` and `FlexiblePortfolioImpl`, `Performance` (analytics), `Strategy` / `DollarCostAverageStrategy`, `Schedule` / `BuySchedule`, `Transaction`, `StockStatistic` |
| View (`src/view/`) | `GUIView` (Swing), `IViewImpl` (console), `CreateStrategyPage` |
| Controller (`src/controller/`) | `StockControllerImpl` (console), `StockControllerImplGUI` (GUI), `StockData` / `FetchFromAlphaVantage` (price fetching and caching), `Persistence` (CSV save/load) |

Patterns in use: **MVC** throughout, **Strategy** for investment
strategies (`Strategy` interface, `DollarCostAverageStrategy`), and a
**Builder** (`PortfolioBuilder` in `InflexiblePortfolioImpl`) for
constructing portfolios.

## Project Structure

```text
StockPortfolioManagement/
├── src/
│   ├── Main.java                  # Entry point: GUI by default, -text for console
│   ├── model/                     # Portfolios, strategies, analytics
│   ├── view/                      # Swing GUI and console views
│   └── controller/                # Controllers, Alpha Vantage fetching, persistence
├── test/
│   ├── model/ModelTest.java       # Model tests
│   ├── controller/                # ControllerTest, NewControllerTest, MockModel, MockView
│   └── testFiles/                 # Test fixtures
├── res/
│   ├── Assignment4.jar            # Prebuilt runnable jar
│   ├── stocks.csv                 # Ticker symbols and stock names for validation
│   ├── jdatepicker-1.3.4.jar      # Date picker library for the GUI
│   ├── DESIGN-README.txt          # Design notes
│   ├── SETUP-README.txt           # Setup notes
│   └── README.txt                 # Additional notes
├── stocks.csv                     # Ticker list (also at repo root)
└── Assignment4.iml                # IntelliJ module file
```

## How to Run

**First, set your Alpha Vantage API key.** Prices are downloaded from
Alpha Vantage, which needs a free API key
([get one here](https://www.alphavantage.co/support/#api-key)). The key is
read from an environment variable, so it never lives in the code:

```bash
export ALPHA_VANTAGE_API_KEY=your_key_here
```

Without a key the app still starts (and shows a warning), but fetching new
prices fails. The free tier is rate-limited, which is why fetched prices are
cached locally under `Data/`.

**Option 1 — Run the prebuilt jar** (from the repository root, so
`stocks.csv` is found):

```bash
java -jar res/Assignment4.jar          # Swing GUI (default)
java -jar res/Assignment4.jar -text    # Text-based console mode
```

**Option 2 — Build from source** (Java 11+):

```bash
mkdir -p out
javac -d out -cp res/jdatepicker-1.3.4.jar $(find src -name "*.java")
java -cp out:res/jdatepicker-1.3.4.jar Main          # GUI
java -cp out:res/jdatepicker-1.3.4.jar Main -text    # console
```

You can also open the folder in IntelliJ IDEA (`Assignment4.iml`), add
`res/jdatepicker-1.3.4.jar` as a library, and run `Main`.

**Notes**

- The GUI opens by default; use `-text` for the console interface.
- Prices are only available for dates on which the market was open. For a
  weekend or holiday, the app reports that no data was found for that date.
- A stock cannot be bought in a flexible portfolio before its listing date.
- For performance and statistics, the end date must not be in the future.

## Tests

JUnit 4 tests cover the model and controllers, with mock model/view classes
for controller tests:

- `test/model/ModelTest.java`
- `test/controller/ControllerTest.java`
- `test/controller/NewControllerTest.java`

Run them from IntelliJ (JUnit 4.13.1) or your preferred JUnit runner with
`src` and `test` on the classpath.
