
package com.Login;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.TimeoutException;
import java.time.Duration;

import org.testng.annotations.Test;
import com.utility.Baseclass;

public class login extends Baseclass {

    @Test
    public void verifyLoginTest() {

        WebDriverWait wait =
            new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement email = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@type='email']")
            )
        );

        email.sendKeys("admin@gmail.com");

        WebElement password = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@type='password']")
            )
        );

        password.sendKeys("admin123");

        WebElement loginButton = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Login']")
            )
        );

        loginButton.click();
    }
}
