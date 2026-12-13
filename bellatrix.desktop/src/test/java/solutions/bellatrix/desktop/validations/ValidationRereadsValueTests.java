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

package solutions.bellatrix.desktop.validations;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.desktop.components.DesktopComponent;
import solutions.bellatrix.desktop.components.contracts.ComponentChecked;
import solutions.bellatrix.desktop.components.contracts.ComponentText;
import solutions.bellatrix.desktop.findstrategies.XPathFindStrategy;

/**
 * Validate* methods must read the component again on every poll. The fake components change their
 * value after a few reads; a validation that captured the first value times out (validationsTimeout
 * is 2 s in testFrameworkSettings.unittest.json).
 */
public class ValidationRereadsValueTests {
    private static final int READS_BEFORE_CHANGE = 3;

    static class ChangingText extends DesktopComponent implements ComponentText {
        int reads;

        ChangingText() {
            setFindStrategy(new XPathFindStrategy("//Text"));
        }

        @Override
        public String getText() {
            reads++;
            return reads > READS_BEFORE_CHANGE ? "ready" : "loading";
        }
    }

    static class ChangingCheckBox extends DesktopComponent implements ComponentChecked {
        int reads;

        ChangingCheckBox() {
            setFindStrategy(new XPathFindStrategy("//CheckBox"));
        }

        @Override
        public boolean isChecked() {
            reads++;
            return reads > READS_BEFORE_CHANGE;
        }
    }

    static class CountingText extends DesktopComponent implements ComponentText {
        int reads;

        CountingText() {
            setFindStrategy(new XPathFindStrategy("//Text"));
        }

        @Override
        public String getText() {
            reads++;
            return "read " + reads;
        }
    }

    @Test
    public void validateTextIsPassesWhenTextChangesDuringTheWait() {
        var text = new ChangingText();

        Assertions.assertDoesNotThrow(() -> text.validateTextIs("ready"));
        Assertions.assertTrue(text.reads > READS_BEFORE_CHANGE);
    }

    @Test
    public void validateIsCheckedPassesWhenStateChangesDuringTheWait() {
        var checkBox = new ChangingCheckBox();

        Assertions.assertDoesNotThrow(checkBox::validateIsChecked);
        Assertions.assertTrue(checkBox.reads > READS_BEFORE_CHANGE);
    }

    @Test
    public void failedValidationReportsTheLastReadValue() {
        var text = new CountingText();

        var error = Assertions.assertThrows(AssertionError.class, () -> text.validateTextIs("never"));

        Assertions.assertTrue(text.reads > 1, "the text was read only once");
        Assertions.assertTrue(error.getMessage().contains("but was 'read " + text.reads + "'"), error.getMessage());
    }
}
