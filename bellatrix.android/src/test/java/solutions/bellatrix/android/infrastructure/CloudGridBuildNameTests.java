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

package solutions.bellatrix.android.infrastructure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.android.configuration.GridSettings;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CloudGridBuildNameTests {
    private final AppConfiguration appConfiguration = new AppConfiguration(Lifecycle.RESTART_EVERY_TIME, "14", "Pixel 8", "/apps/ApiDemos.apk", "io.appium.android.apis", ".ApiDemos");

    @AfterEach
    public void clearBuildNameProperty() {
        System.clearProperty("buildName");
    }

    @Test
    public void buildArgumentFromGridSettingsIsUsedWhenBuildNameIsNotSet() {
        // src/test/resources/application.properties has no buildName entry.
        var caps = DriverService.createGridModeOptions(appConfiguration, gridSettingsWithBuild("nightly-build"), "cloudBuildName");

        Assertions.assertEquals("nightly-build", cloudOptions(caps).get("build"));
    }

    @Test
    public void buildNameSystemPropertyOverridesBuildArgument() {
        System.setProperty("buildName", "ci-42");

        var caps = DriverService.createGridModeOptions(appConfiguration, gridSettingsWithBuild("nightly-build"), "cloudBuildName");

        Assertions.assertEquals("ci-42", cloudOptions(caps).get("build"));
    }

    private static Map<?, ?> cloudOptions(org.openqa.selenium.MutableCapabilities caps) {
        return (Map<?, ?>)caps.getCapability("bstack:options");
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
