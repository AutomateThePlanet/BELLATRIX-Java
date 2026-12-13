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

package solutions.bellatrix.desktop.findstrategies;

import io.appium.java_client.windows.WindowsDriver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

import static org.mockito.Mockito.*;

public class XPathFindStrategyTests {
    private static final String XPATH = "//Button[@Name='Five']";

    @Test
    public void findAllElementsOnDriverSearchesByXPath() {
        var driver = mock(WindowsDriver.class);
        var element = mock(WebElement.class);
        when(driver.findElements(any(By.class))).thenReturn(List.of(element));

        var result = new XPathFindStrategy(XPATH).findAllElements(driver);

        verify(driver).findElements(By.xpath(XPATH));
        Assertions.assertEquals(List.of(element), result);
    }

    @Test
    public void findElementOnDriverSearchesByXPath() {
        var driver = mock(WindowsDriver.class);

        new XPathFindStrategy(XPATH).findElement(driver);

        verify(driver).findElement(By.xpath(XPATH));
    }
}
