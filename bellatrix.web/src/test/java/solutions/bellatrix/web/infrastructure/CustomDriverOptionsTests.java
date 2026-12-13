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

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

public class CustomDriverOptionsTests {
    private final BrowserConfiguration browserConfiguration = new BrowserConfiguration(Browser.CHROME_HEADLESS, Lifecycle.RESTART_EVERY_TIME, "customDriverOptions");

    @AfterEach
    public void clearCustomDriverOptions() {
        DriverService.getCustomDriverOptions().clear();
    }

    @Test
    public void customDriverOptionsReachRegularModeOptions() {
        DriverService.addDriverOptions("bellatrix:runName", "nightly");

        var options = DriverService.createRegularModeOptions(browserConfiguration);

        Assertions.assertEquals("nightly", options.getCapability("bellatrix:runName"));
    }

    @Test
    public void customDriverOptionsOverrideFrameworkDefaults() {
        DriverService.addDriverOptions("unhandledPromptBehavior", "dismiss");

        var options = DriverService.createRegularModeOptions(browserConfiguration);

        Assertions.assertEquals("dismiss", options.getCapability("unhandledPromptBehavior"));
    }

    @Test
    public void customDriverOptionsReachGridModeCapabilities() {
        DriverService.addDriverOptions("se:recordVideo", "true");

        var caps = DriverService.createGridModeCapabilities(browserConfiguration, gridSettings("grid"));

        Assertions.assertEquals("true", caps.getCapability("se:recordVideo"));
    }

    @Test
    public void customDriverOptionsReachCloudGridModeCapabilities() {
        DriverService.addDriverOptions("bellatrix:runName", "nightly");

        var caps = DriverService.createCloudGridModeCapabilities(browserConfiguration, gridSettings("browserstack"));

        Assertions.assertEquals("nightly", caps.getCapability("bellatrix:runName"));
    }

    @Test
    public void customDriverOptionsCanBeAddedFromAnotherThread() {
        var added = CompletableFuture.runAsync(() -> DriverService.addDriverOptions("bellatrix:runName", "nightly"));

        Assertions.assertDoesNotThrow(() -> added.get());
    }

    private static GridSettings gridSettings(String providerName) {
        var gridSettings = new GridSettings();
        gridSettings.setProviderName(providerName);
        gridSettings.setOptionsName("bstack:options");
        gridSettings.setUrl("http://localhost:4444/wd/hub");
        gridSettings.setArguments(new ArrayList<>());
        return gridSettings;
    }
}
