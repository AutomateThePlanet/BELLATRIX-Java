package controls.email;

import common.configuration.TestPagesSettings;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.core.configuration.ConfigurationService;
import solutions.bellatrix.web.components.Div;
import solutions.bellatrix.web.components.EmailInput;
import solutions.bellatrix.web.infrastructure.Browser;
import solutions.bellatrix.web.infrastructure.ExecutionBrowser;
import solutions.bellatrix.web.infrastructure.Lifecycle;
import solutions.bellatrix.web.infrastructure.junit.WebTest;

@ExecutionBrowser(browser = Browser.CHROME_HEADLESS, lifecycle = Lifecycle.REUSE_IF_STARTED)
public class EmailControlTests extends WebTest {
    @BeforeEach
    public void testInit() {
        var url = ConfigurationService.get(TestPagesSettings.class).getEmailLocalPage();
        app().navigate().toLocalPage(url);
    }

    @Test
    public void inputEventRaised_when_setEmail() {
        var emailInput = app().create().byId(EmailInput.class, "myEmail11");

        emailInput.setEmail("aangelov@bellatrix.solutions");

        Assertions.assertEquals("aangelov@bellatrix.solutions", app().create().byId(Div.class, "myEmail11InputEventValue").getText());
    }

    @Test
    public void emailSet_when_valueContainsApostrophe() {
        var emailInput = app().create().byId(EmailInput.class, "myEmail11");

        emailInput.setEmail("o'brien@bellatrix.solutions");

        Assertions.assertEquals("o'brien@bellatrix.solutions", emailInput.getEmail());
    }
}
