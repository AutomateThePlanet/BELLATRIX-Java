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

package solutions.bellatrix.ios.infrastructure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MobileWebAppConfigurationTests {
    @AfterEach
    public void clearCustomDriverOptions() {
        DriverService.getCustomDriverOptions().clear();
    }

    @Test
    public void mobileWebAppConfigurationHasAppiumOptions() {
        Assertions.assertNotNull(new AppConfiguration(true).getAppiumOptions());
    }

    @Test
    public void mobileWebCapabilitiesAreCreatedWithBrowserAndCustomOptions() {
        DriverService.addDriverOptions("safariAllowPopups", "true");

        var caps = Assertions.assertDoesNotThrow(() -> DriverService.createRegularModeOptions(new AppConfiguration(true)));

        Assertions.assertEquals("Safari", caps.getBrowserName());
        Assertions.assertEquals("true", caps.getCapability("safariAllowPopups"));
    }
}
