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

package configuration;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.core.configuration.ConfigurationService;
import solutions.bellatrix.desktop.configuration.DesktopSettings;

public class DesktopSettingsSampleTests {
    @Test
    public void devSampleSettingsDownloadTheDemoApp() {
        assertSampleSettingsDownloadTheDemoApp("dev");
    }

    @Test
    public void qaSampleSettingsDownloadTheDemoApp() {
        assertSampleSettingsDownloadTheDemoApp("qa");
    }

    private void assertSampleSettingsDownloadTheDemoApp(String environment) {
        var json = ConfigurationService.getFileAsString(String.format("testFrameworkSettings.%s.json", environment));
        var section = JsonParser.parseString(json).getAsJsonObject().get(ConfigurationService.getSectionName(DesktopSettings.class));

        Assertions.assertNotNull(section, "the sample settings file has no DesktopSettings section");
        var settings = new Gson().fromJson(section, DesktopSettings.class);
        Assertions.assertEquals(Boolean.TRUE, settings.getDownloadDemoApps(), "the sample settings should download the demo apps");
        // DownloadDemoAppsPlugin downloads into ${user.home}, so the sample app path has to point there.
        Assertions.assertEquals("${user.home}/WPFSampleApp.exe", settings.getDefaultAppPath());
    }
}
