/*
 * Copyright 2026 Automate The Planet Ltd.
 * Author: Anton Angelov
 * Licensed under the Apache License, Version 2.0 (the "License");
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package solutions.bellatrix.web.infrastructure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.web.configuration.GridSettings;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CloudGridBuildNameTests {
    private final BrowserConfiguration browserConfiguration = new BrowserConfiguration(Browser.CHROME, Lifecycle.RESTART_EVERY_TIME, "cloudBuildName");

    @AfterEach
    public void clearBuildNameProperty() {
        System.clearProperty("buildName");
    }

    @Test
    public void buildArgumentFromGridSettingsIsUsedWhenBuildNameIsNotSet() {
        // src/test/resources/application.properties has no buildName entry.
        var caps = DriverService.createCloudGridModeCapabilities(browserConfiguration, gridSettingsWithBuild("nightly-build"));

        Assertions.assertEquals("nightly-build", cloudOptions(caps).get("build"));
    }

    @Test
    public void buildNameSystemPropertyOverridesBuildArgument() {
        System.setProperty("buildName", "ci-42");

        var caps = DriverService.createCloudGridModeCapabilities(browserConfiguration, gridSettingsWithBuild("nightly-build"));

        Assertions.assertEquals("ci-42", cloudOptions(caps).get("build"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> cloudOptions(org.openqa.selenium.MutableCapabilities caps) {
        return (Map<String, Object>)caps.getCapability("bstack:options");
    }

    private static GridSettings gridSettingsWithBuild(String build) {
        var arguments = new HashMap<String, Object>();
        arguments.put("build", build);

        var gridSettings = new GridSettings();
        gridSettings.setProviderName("browserstack");
        gridSettings.setOptionsName("bstack:options");
        gridSettings.setUrl("https://hub.browserstack.com/wd/hub");
        gridSettings.setArguments(List.of(arguments));
        return gridSettings;
    }
}
