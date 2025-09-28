package yatraCalendar;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class yatraAutomation {
	public static void main(String[] args) throws InterruptedException {
		// launch browser
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--disable-notifications");// disable notifications
		WebDriver wd = new ChromeDriver();
		wd.get("https://www.yatra.com/");
		wd.manage().window().maximize();
		// close popup
		WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(10));
		try {
			// Wait for the login popup cross icon and click it
			WebElement closeIcon = wait
					.until(ExpectedConditions.elementToBeClickable(By.cssSelector("img[alt='cross']")));
			closeIcon.click();
			System.out.println("Login popup closed successfully.");
		} catch (Exception e) {
			System.out.println("No login popup appeared or unable to close it.");
		}
		// locators--> By.id, By.name, By.className, By.xpath, By.cssSelector,
		// By.linkText, By.partialLinkText, By.tagName
		By departureDateLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\" and @role=\"button\"]");
		WebDriverWait wait1 = new WebDriverWait(wd, Duration.ofSeconds(10));
		WebElement departureDateButton = wait1.until(ExpectedConditions.elementToBeClickable(departureDateLocator));
		// WebElement deparuteDateButton = wd.findElement(departureDateLocator);
		departureDateButton.click();

//		// select date
//		By calendarMonthsLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
//		List<WebElement> calndarMonths = wd.findElements(calendarMonthsLocator);
//		System.out.println("Number of months displayed: " + calndarMonths.size());
		WebElement currentMonthWebElement = selectTheMonthFromCalendar(wait, 0); // current Month
		WebElement nextMonthWebElement = selectTheMonthFromCalendar(wait, 1); // Next Month

		Thread.sleep(2000);
		String lowestPriceForCurrentMonth = getMeLowestPrice(currentMonthWebElement);
		String lowestPriceForNextMonth = getMeLowestPrice(nextMonthWebElement);
		System.out.println(lowestPriceForCurrentMonth);
		System.out.println(lowestPriceForNextMonth);
		compareTwoMonthsPrices(lowestPriceForCurrentMonth, lowestPriceForNextMonth);
	}

	public static String getMeLowestPrice(WebElement monthWebElement) {
		By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
		List<WebElement> junePriceList = monthWebElement.findElements(priceLocator);

		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		for (WebElement price : junePriceList) {

			// Tell which is the lowest price!!
			String priceString = price.getText();
			if (priceString.length() > 0) {
				priceString = priceString.replace("₹", "").replace(",", "");
				// System.out.println(priceString);
				// Find the smallest Number!!
				// Convert the String value into Integer
				int priceInt = Integer.parseInt(priceString);
				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement = price;
				}
			}
		}

		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));

		String result = dateElement.getAttribute("aria-label") + "--- Price is Rs" + lowestPrice;
		return result;
	}

	public static WebElement selectTheMonthFromCalendar(WebDriverWait wait, int index) {
		By calendarMonthsLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
		List<WebElement> calendarMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarMonthsLocator));
		System.out.println(calendarMonthsList.size());
		WebElement monthCalendarWebElement = calendarMonthsList.get(index);
		return monthCalendarWebElement;
	}

	public static void compareTwoMonthsPrices(String currentMonthPrice, String nextMonthPrice) {

		int currentMonthRSIndex = currentMonthPrice.indexOf("Rs");
		int nextMonthRSIndex = nextMonthPrice.indexOf("Rs");

		String currentPrice = currentMonthPrice.substring(currentMonthRSIndex + 2);
		String nextPrice = nextMonthPrice.substring(nextMonthRSIndex + 2);

		int current = Integer.parseInt(currentPrice);
		int next = Integer.parseInt(nextPrice);

		if (current < next) {
			System.out.println("The lowest price for the two months is" + current);
		}

		else if (current == next) {
			System.out.println("Price is same for both months! Choose whatever you prefer!!");

		}

		else {
			System.out.println("The lowest price for the two months is" + next);

		}
	}

}
