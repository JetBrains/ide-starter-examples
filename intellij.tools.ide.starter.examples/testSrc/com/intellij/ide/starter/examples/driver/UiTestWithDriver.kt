package com.intellij.ide.starter.examples.driver

import com.intellij.driver.sdk.ui.components.UiComponent.Companion.waitFound
import com.intellij.driver.sdk.ui.components.common.codeEditor
import com.intellij.driver.sdk.ui.components.common.ideFrame
import com.intellij.driver.sdk.ui.components.common.toolwindows.projectView
import com.intellij.ide.starter.config.ConfigurationStorage
import com.intellij.ide.starter.config.splitMode
import com.intellij.ide.starter.driver.engine.runIdeWithDriver
import com.intellij.ide.starter.examples.data.IdeaUltimateCases
import com.intellij.ide.starter.junit5.hyphenateWithClass
import com.intellij.ide.starter.runner.CurrentTestMethod
import com.intellij.ide.starter.runner.Starter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.time.Duration.Companion.minutes

class UiTestWithDriver {

  /**
   * Opens the editor from the project view, navigates to a specific line in the editor,
   * and inserts a comment line at the caret position.
   *
   * @param splitMode Determines the mode of execution. If true, the test runs on a remote development environment
   * with IDE backend and frontend running on the same host.
   */
  @ParameterizedTest(name = "split-mode={0}")
  @ValueSource(booleans = [false, true])
  fun openEditorFromStructureViewEnterCommentLine(splitMode: Boolean) {
    ConfigurationStorage.splitMode(splitMode)

    val testContext = Starter
      .newContext(CurrentTestMethod.hyphenateWithClass() + if (splitMode) "-split" else "",
        IdeaUltimateCases.GradleJUnitStarter)
      .apply { System.getenv("LICENSE_KEY")?.takeIf { it.isNotBlank() }?.let { setLicense(it) } }
      .prepareProjectCleanImport()

    testContext.runIdeWithDriver().useDriverAndCloseIde {
      ideFrame {
        waitForIndicators(5.minutes)
        leftToolWindowToolbar.projectButton
          .open()

        projectView {
          projectViewTree
            .waitFound()
            .doubleClickPath("junit-jupiter-starter-gradle", "src", "main", "java", "com.example.project", "Calculator", fullMatch = false)
        }

        codeEditor().click()

        codeEditor().apply {
          waitFound()
          goToLine(13)

          // p{caret}ublic class Calculator {
          assertEquals(13, getCaretLine()) { "Cursor at the wrong line" }

          // public class Calculator {{caret}
          goToPosition(13, 26)
          keyboard {
            enter()
            typeText("// comment line 123")
          }

          assertTrue(text.contains("// comment line 123")) { "Editor doesn't contain the entered text" }
        }
      }
    }
  }
}