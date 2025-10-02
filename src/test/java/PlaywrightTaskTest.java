import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import org.junit.jupiter.api.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlaywrightTaskTest {

    private static Playwright playwright;
    private static Browser browser;

    private BrowserContext context;
    private Page page;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setChannel("chrome")
                        .setSlowMo(500)
        );
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @BeforeEach
    void createContextAndPage() {
        context = browser.newContext();
        page = context.newPage();
    }

    @AfterEach
    void closeContext() {
        if (context != null) context.close();
    }

    @Test
    void userCanLoginAndAddUser() {
        String employeeName;
        String username = "Test12345";
        String password = "test1234";
        String firstName = "Jon";
        String lastName = "Snow";

        employeeName = firstName + " " + lastName;

        // Log in as Admin and navigate to the dashboard
        loginAsAdmin();

        // Navigate to-> Admin
        // check if username already exists, and if it does, delete it
        page.locator("a[href*='viewAdminModule']").click();
        page.locator("(//input[contains(@class,'oxd-input') and contains(@class,'oxd-input--active')])[2]").fill(username);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(" Search ")).click();

        if (page.getByText("No Records Found", new Page.GetByTextOptions().setExact(true)).first().isVisible()) {
            assertThat(page.getByText("No Records Found", new Page.GetByTextOptions().setExact(true)).first()).isVisible();
        }else{
            page.locator(".oxd-checkbox-wrapper:has(input[value='0'])").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(" Delete Selected ")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(" Yes, Delete ")).click();
        }

        // Navigate to -> PIM
        page.locator("a[href*='viewPimModule']").click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(" Add ")).click();
        page.locator("[name='firstName']").fill(firstName);
        page.locator("[name='lastName']").fill(lastName);
        page.locator("[type='submit']").click();

        // Navigate to -> Admin
        page.locator("a[href*='viewAdminModule']").click();
        page.waitForURL("**/admin/viewSystemUsers");

        // Add user
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(" Add ")).click();
        page.locator(".oxd-select-wrapper").nth(0).click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("ESS")).click();
        page.locator(".oxd-select-wrapper").nth(1).click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("Enabled")).click();

        page.getByPlaceholder("Type for hints...").fill(employeeName);
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(employeeName)).first().click();

        page.locator("//input[contains(@class,'oxd-input') and @autocomplete='off']").nth(0).fill(username);
        page.locator("//input[contains(@class,'oxd-input') and @autocomplete='off']").nth(1).fill(password);
        page.locator("//input[contains(@class,'oxd-input') and @autocomplete='off']").nth(2).fill(password);

        page.locator("button[type='submit'], [value=' Save ']").click();

        // Check if the user was successfully saved
        assertThat(page.locator("p.oxd-text--toast-message.oxd-toast-content-text")).containsText("Successfully Saved");
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName(username))).isVisible();
    }

    @Test
    void dashboardLinksNavigateToCorrectPages() {

        // Log in as Admin and navigate to the dashboard
        loginAsAdmin();

        // Admin page
        page.locator("a[href*='viewAdminModule']").click();
        Locator adminHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(adminHeader).isVisible();
        assertThat(adminHeader).hasText("Admin");

        // PIM page
        page.locator("a[href*='viewPimModule']").click();
        Locator pimHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(pimHeader).isVisible();
        assertThat(pimHeader).hasText("PIM");

        // Leave page
        page.locator("a[href*='viewLeaveModule']").click();
        Locator leaveHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(leaveHeader).isVisible();
        assertThat(leaveHeader).hasText("Leave");

        // Time page
        page.locator("a[href*='viewTimeModule']").click();
        Locator timeHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(timeHeader).isVisible();
        assertThat(timeHeader).hasText("Time");

        // Recruitment page
        page.locator("a[href*='viewRecruitmentModule']").click();
        Locator recruitmentHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(recruitmentHeader).isVisible();
        assertThat(recruitmentHeader).hasText("Recruitment");

        // My Info page
        page.locator("a[href*='viewMyDetails']").click();
        Locator myInfoHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(myInfoHeader).isVisible();
        assertThat(myInfoHeader).hasText("PIM");

        // Performance page
        page.locator("a[href*='viewPerformanceModule']").click();
        Locator performanceHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(performanceHeader).isVisible();
        assertThat(performanceHeader).hasText("Performance");

        // Dashboard page
        page.locator("a[href*='dashboard/index']").click();
        Locator dashboardHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(dashboardHeader).isVisible();
        assertThat(dashboardHeader).hasText("Dashboard");

        // Directory page
        page.locator("a[href*='viewDirectory']").click();
        Locator directoryHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(directoryHeader).isVisible();
        assertThat(directoryHeader).hasText("Directory");

        // Maintenance page
        page.locator("a[href*='viewMaintenanceModule']").click();
        Locator maintenanceHeader = page.locator("h6.oxd-text.oxd-text--h6.orangehrm-admin-access-title").first();
        assertThat(maintenanceHeader).isVisible();
        assertThat(maintenanceHeader).hasText("Administrator Access");
        page.locator("[type='button']").click();

        // Claim page
        page.locator("a[href*='viewClaimModule']").click();
        Locator claimHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(claimHeader).isVisible();
        assertThat(claimHeader).hasText("Claim");

        // Buzz page
        page.locator("a[href*='viewBuzz']").click();
        Locator buzzHeader = page.locator("h6.oxd-topbar-header-breadcrumb-module").first();
        assertThat(buzzHeader).isVisible();
        assertThat(buzzHeader).hasText("Buzz");

    }

    // Log in as Admin and navigate to the dashboard
    private void loginAsAdmin() {
        page.navigate("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login",
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.COMMIT));
        page.locator("[name='username']").fill("Admin");
        page.locator("[name='password']").fill("admin123");
        page.locator("[type='submit']").click();
        page.waitForURL("**/dashboard/**");
    }
}
